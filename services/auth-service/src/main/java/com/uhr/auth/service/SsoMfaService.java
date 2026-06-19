package com.uhr.auth.service;

import com.uhr.auth.entity.SsoProvider;
import com.uhr.auth.entity.UserMfa;
import com.uhr.auth.repository.SsoProviderRepository;
import com.uhr.auth.repository.UserMfaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
@RequiredArgsConstructor
public class SsoMfaService {

  private final SsoProviderRepository ssoRepo;
  private final UserMfaRepository mfaRepo;

  // ─── SSO Providers ───────────────────────────────────────────────
  public List<SsoProvider> listSsoProviders(UUID companyId) {
    return ssoRepo.findByCompanyIdAndIsActiveTrue(companyId);
  }

  public SsoProvider getSsoProvider(UUID id) {
    return ssoRepo.findById(id).orElseThrow(() -> new RuntimeException("SSO provider not found"));
  }

  @Transactional
  public SsoProvider createSsoProvider(SsoProvider provider) {
    return ssoRepo.save(provider);
  }

  @Transactional
  public SsoProvider updateSsoProvider(UUID id, SsoProvider updated) {
    SsoProvider existing = getSsoProvider(id);
    existing.setName(updated.getName());
    existing.setProtocol(updated.getProtocol());
    existing.setClientId(updated.getClientId());
    existing.setClientSecret(updated.getClientSecret());
    existing.setMetadataUrl(updated.getMetadataUrl());
    existing.setAuthorizationUrl(updated.getAuthorizationUrl());
    existing.setTokenUrl(updated.getTokenUrl());
    existing.setUserinfoUrl(updated.getUserinfoUrl());
    existing.setIssuer(updated.getIssuer());
    existing.setRedirectUri(updated.getRedirectUri());
    existing.setCertificate(updated.getCertificate());
    existing.setDomainHint(updated.getDomainHint());
    existing.setIsActive(updated.getIsActive());
    existing.setAllowIdpInitiated(updated.getAllowIdpInitiated());
    return ssoRepo.save(existing);
  }

  @Transactional
  public void deleteSsoProvider(UUID id) {
    ssoRepo.deleteById(id);
  }

  public SsoProvider resolveByDomain(String email) {
    String domain = email.substring(email.indexOf('@') + 1);
    return ssoRepo.findByDomainHint(domain).stream().filter(SsoProvider::getIsActive).findFirst()
        .orElse(null);
  }

  // ─── MFA ─────────────────────────────────────────────────────────
  public UserMfa getMfaStatus(UUID userId) {
    return mfaRepo.findByUserId(userId).orElse(null);
  }

  public boolean isMfaEnabled(UUID userId) {
    return mfaRepo.existsByUserIdAndIsEnabledTrue(userId);
  }

  @Transactional
  public UserMfa enableMfa(UUID userId, String mfaType) {
    UserMfa mfa = mfaRepo.findByUserId(userId).orElseGet(() -> UserMfa.builder()
        .userId(userId)
        .mfaType(mfaType != null ? mfaType : "TOTP")
        .build());

    if ("TOTP".equals(mfa.getMfaType())) {
      mfa.setTotpSecret(generateBase32Secret(20));
      mfa.setTotpIssuer("U Hr");
    }
    mfa.setIsEnabled(false); // requires verification first
    mfa.setIsVerified(false);
    mfa.setFailedAttempts(0);
    return mfaRepo.save(mfa);
  }

  @Transactional
  public boolean verifyMfaSetup(UUID userId, String code) {
    UserMfa mfa = mfaRepo.findByUserId(userId)
        .orElseThrow(() -> new RuntimeException("MFA not initiated for this user"));

    if (verifyTotp(mfa.getTotpSecret(), code)) {
      mfa.setIsEnabled(true);
      mfa.setIsVerified(true);
      mfa.setBackupCodes(generateBackupCodes());
      mfaRepo.save(mfa);
      return true;
    }
    mfa.setFailedAttempts(mfa.getFailedAttempts() + 1);
    if (mfa.getFailedAttempts() >= 5) {
      mfa.setLockedUntil(Instant.now().plus(15, ChronoUnit.MINUTES));
    }
    mfaRepo.save(mfa);
    return false;
  }

  @Transactional
  public void disableMfa(UUID userId) {
    mfaRepo.findByUserId(userId).ifPresent(mfa -> {
      mfa.setIsEnabled(false);
      mfa.setIsVerified(false);
      mfa.setTotpSecret(null);
      mfa.setBackupCodes(null);
      mfaRepo.save(mfa);
    });
  }

  @Transactional
  public boolean validateMfaCode(UUID userId, String code) {
    UserMfa mfa = mfaRepo.findByUserId(userId).orElse(null);
    if (mfa == null || !Boolean.TRUE.equals(mfa.getIsEnabled())) return true; // MFA not required

    if (mfa.getLockedUntil() != null && mfa.getLockedUntil().isAfter(Instant.now())) {
      return false;
    }

    if (verifyTotp(mfa.getTotpSecret(), code) || verifyBackupCode(mfa, code)) {
      mfa.setFailedAttempts(0);
      mfa.setLastUsedAt(Instant.now());
      mfaRepo.save(mfa);
      return true;
    }

    mfa.setFailedAttempts(mfa.getFailedAttempts() + 1);
    if (mfa.getFailedAttempts() >= 5) {
      mfa.setLockedUntil(Instant.now().plus(15, ChronoUnit.MINUTES));
    }
    mfaRepo.save(mfa);
    return false;
  }

  // ─── TOTP URI (for QR code generation) ──────────────────────────
  public String getTotpUri(UUID userId) {
    UserMfa mfa = mfaRepo.findByUserId(userId)
        .orElseThrow(() -> new RuntimeException("MFA not configured"));
    return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s&digits=6&period=30",
        mfa.getTotpIssuer(), mfa.getTotpAccount(), mfa.getTotpSecret(), mfa.getTotpIssuer());
  }

  // ─── Helpers ─────────────────────────────────────────────────────
  private String generateBase32Secret(int length) {
    String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    SecureRandom sr = new SecureRandom();
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) sb.append(chars.charAt(sr.nextInt(chars.length())));
    return sb.toString();
  }

  /**
   * RFC 6238 TOTP implementation using HMAC-SHA1.
   * Validates against current time window and ±1 window (90 seconds total).
   */
  private boolean verifyTotp(String secret, String code) {
    if (secret == null || code == null || code.length() != 6) return false;
    try {
      long timeWindow = Instant.now().getEpochSecond() / 30;
      for (long offset = -1; offset <= 1; offset++) {
        String expected = generateTotpCode(secret, timeWindow + offset);
        if (code.equals(expected)) return true;
      }
    } catch (Exception e) {
      return false;
    }
    return false;
  }

  /**
   * Generates a 6-digit TOTP code for the given secret and time counter.
   * Uses HMAC-SHA1 per RFC 4226/6238 with dynamic truncation.
   */
  private String generateTotpCode(String base32Secret, long timeCounter) throws Exception {
    byte[] secretBytes = base32Decode(base32Secret);
    Mac mac = Mac.getInstance("HmacSHA1");
    mac.init(new SecretKeySpec(secretBytes, "HmacSHA1"));

    byte[] timeBytes = new byte[8];
    long t = timeCounter;
    for (int i = 7; i >= 0; i--) {
      timeBytes[i] = (byte) (t & 0xFF);
      t >>= 8;
    }
    byte[] hash = mac.doFinal(timeBytes);

    int offset = hash[hash.length - 1] & 0x0F;
    int binary = ((hash[offset] & 0x7F) << 24)
        | ((hash[offset + 1] & 0xFF) << 16)
        | ((hash[offset + 2] & 0xFF) << 8)
        | (hash[offset + 3] & 0xFF);
    int otp = binary % 1_000_000;
    return String.format("%06d", otp);
  }

  /** Decode Base32 (RFC 4648) to byte array. */
  private byte[] base32Decode(String input) {
    String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    String normalized = input.toUpperCase().replaceAll("[^A-Z2-7]", "");
    int numBytes = normalized.length() * 5 / 8;
    byte[] result = new byte[numBytes];
    int bits = 0, value = 0, index = 0;
    for (char c : normalized.toCharArray()) {
      value = (value << 5) | alphabet.indexOf(c);
      bits += 5;
      if (bits >= 8) {
        bits -= 8;
        result[index++] = (byte) (value >> bits);
      }
    }
    return result;
  }

  private String generateBackupCodes() {
    SecureRandom sr = new SecureRandom();
    List<String> codes = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      codes.add(String.format("%04d-%04d", sr.nextInt(10000), sr.nextInt(10000)));
    }
    return String.join(",", codes);
  }

  /** Verify and consume a backup code, persisting the updated list. */
  private boolean verifyBackupCode(UserMfa mfa, String code) {
    if (mfa.getBackupCodes() == null || code == null) return false;
    String[] codes = mfa.getBackupCodes().split(",");
    for (int i = 0; i < codes.length; i++) {
      if (codes[i].trim().equals(code.trim()) && !"USED".equals(codes[i].trim())) {
        codes[i] = "USED";
        mfa.setBackupCodes(String.join(",", codes));
        mfaRepo.save(mfa);
        return true;
      }
    }
    return false;
  }
}
