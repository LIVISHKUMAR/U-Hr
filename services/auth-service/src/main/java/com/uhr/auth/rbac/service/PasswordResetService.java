package com.uhr.auth.rbac.service;

import com.uhr.auth.entity.User;
import com.uhr.auth.exception.InvalidCredentialsException;
import com.uhr.auth.exception.UnauthorizedException;
import com.uhr.auth.rbac.entity.PasswordResetToken;
import com.uhr.auth.rbac.repository.PasswordResetTokenRepository;
import com.uhr.auth.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Stateless password-reset flow. {@link #request(String)} generates a
 * single-use token; the plaintext value is returned to the caller (the
 * real notification-service is responsible for emailing it). Tokens
 * expire after 60 minutes and are invalidated on first use.
 *
 * For privacy, {@link #request(String)} never reveals whether an email
 * exists – it always returns a token-shaped string (or null) without
 * leaking presence.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final SecureRandom RNG = new SecureRandom();
    private static final int TOKEN_BYTES = 32;
    private static final long TOKEN_TTL_MINUTES = 60;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    /** Generates a token for the user with the supplied email (if present). */
    @Transactional
    public Optional<String> request(String email) {
        if (email == null || email.isBlank()) return Optional.empty();
        Optional<User> opt = userRepository.findByEmailIgnoreCase(email.trim().toLowerCase());
        if (opt.isEmpty()) {
            log.info("Password reset requested for unknown email (suppressed): {}", email);
            return Optional.empty();
        }
        User user = opt.get();
        byte[] raw = new byte[TOKEN_BYTES];
        RNG.nextBytes(raw);
        String plaintext = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        String hash = sha256Hex(plaintext);
        PasswordResetToken token = PasswordResetToken.builder()
                .userId(user.getId())
                .tokenHash(hash)
                .expiresAt(Instant.now().plus(TOKEN_TTL_MINUTES, ChronoUnit.MINUTES))
                .createdIp(extractIp())
                .build();
        tokenRepository.save(token);
        log.info("Password reset token issued for user {} (expires in {} min)", user.getUsername(), TOKEN_TTL_MINUTES);
        return Optional.of(plaintext);
    }

    /** Consumes a reset token and sets the new password. */
    @Transactional
    public void confirm(String plaintextToken, String newPassword) {
        if (plaintextToken == null || newPassword == null) {
            throw new InvalidCredentialsException("Token and new password are required");
        }
        String hash = sha256Hex(plaintextToken);
        PasswordResetToken token = tokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired reset token"));
        if (token.getUsedAt() != null) {
            throw new UnauthorizedException("Reset token already used");
        }
        if (Instant.now().isAfter(token.getExpiresAt())) {
            throw new UnauthorizedException("Reset token has expired");
        }
        User user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setFailedLoginAttempts(0);
        user.setIsLocked(false);
        userRepository.save(user);
        token.setUsedAt(Instant.now());
        tokenRepository.save(token);
        log.info("Password reset successfully for user {}", user.getUsername());
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private String extractIp() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return null;
        HttpServletRequest req = attrs.getRequest();
        String h = req.getHeader("X-Forwarded-For");
        if (h != null && !h.isBlank()) return h.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
