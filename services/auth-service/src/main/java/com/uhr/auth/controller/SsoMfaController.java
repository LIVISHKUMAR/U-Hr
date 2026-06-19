package com.uhr.auth.controller;

import com.uhr.auth.entity.SsoProvider;
import com.uhr.auth.entity.UserMfa;
import com.uhr.auth.service.SsoMfaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/auth/sso")
@RequiredArgsConstructor
public class SsoMfaController {

  private final SsoMfaService service;

  // ─── SSO Providers ───────────────────────────────────────────────
  @GetMapping("/providers")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<List<SsoProvider>> listProviders(@RequestParam UUID companyId) {
    return ResponseEntity.ok(service.listSsoProviders(companyId));
  }

  @GetMapping("/providers/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<SsoProvider> getProvider(@PathVariable UUID id) {
    return ResponseEntity.ok(service.getSsoProvider(id));
  }

  @PostMapping("/providers")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<SsoProvider> createProvider(@RequestBody SsoProvider provider) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.createSsoProvider(provider));
  }

  @PutMapping("/providers/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<SsoProvider> updateProvider(@PathVariable UUID id, @RequestBody SsoProvider provider) {
    return ResponseEntity.ok(service.updateSsoProvider(id, provider));
  }

  @DeleteMapping("/providers/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<Void> deleteProvider(@PathVariable UUID id) {
    service.deleteSsoProvider(id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/resolve")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, Object>> resolveByEmail(@RequestParam String email) {
    SsoProvider provider = service.resolveByDomain(email);
    if (provider == null) return ResponseEntity.ok(Map.of("sso", false));
    return ResponseEntity.ok(Map.of("sso", true, "providerId", provider.getId(), "protocol", provider.getProtocol()));
  }

  // ─── MFA ─────────────────────────────────────────────────────────
  @GetMapping("/mfa/status")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, Object>> mfaStatus(@RequestParam UUID userId) {
    UserMfa mfa = service.getMfaStatus(userId);
    if (mfa == null) return ResponseEntity.ok(Map.of("enabled", false, "verified", false));
    return ResponseEntity.ok(Map.of(
        "enabled", mfa.getIsEnabled(),
        "verified", mfa.getIsVerified(),
        "type", mfa.getMfaType(),
        "locked", mfa.getLockedUntil() != null && mfa.getLockedUntil().isAfter(java.time.Instant.now())
    ));
  }

  @PostMapping("/mfa/enable")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, Object>> enableMfa(@RequestParam UUID userId, @RequestParam(defaultValue = "TOTP") String type) {
    UserMfa mfa = service.enableMfa(userId, type);
    Map<String, Object> resp = new HashMap<>();
    resp.put("status", "PENDING_VERIFICATION");
    resp.put("type", mfa.getMfaType());
    resp.put("secret", mfa.getTotpSecret());
    resp.put("issuer", mfa.getTotpIssuer());
    return ResponseEntity.ok(resp);
  }

  @PostMapping("/mfa/verify")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, Boolean>> verifyMfa(@RequestParam UUID userId, @RequestBody Map<String, String> body) {
    boolean ok = service.verifyMfaSetup(userId, body.getOrDefault("code", ""));
    return ResponseEntity.ok(Map.of("verified", ok));
  }

  @PostMapping("/mfa/disable")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, String>> disableMfa(@RequestParam UUID userId) {
    service.disableMfa(userId);
    return ResponseEntity.ok(Map.of("status", "disabled"));
  }

  @PostMapping("/mfa/validate")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, Boolean>> validateCode(@RequestParam UUID userId, @RequestBody Map<String, String> body) {
    boolean ok = service.validateMfaCode(userId, body.getOrDefault("code", ""));
    return ResponseEntity.ok(Map.of("valid", ok));
  }

  @GetMapping("/mfa/totp-uri")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, String>> totpUri(@RequestParam UUID userId) {
    return ResponseEntity.ok(Map.of("uri", service.getTotpUri(userId)));
  }
}
