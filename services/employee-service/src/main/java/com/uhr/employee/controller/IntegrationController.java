package com.uhr.employee.controller;

import com.uhr.employee.entity.ApiKey;
import com.uhr.employee.entity.WebhookEvent;
import com.uhr.employee.entity.WebhookSubscription;
import com.uhr.employee.service.IntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/integrations")
@RequiredArgsConstructor
public class IntegrationController {

  private final IntegrationService service;

  // ─── Webhook Subscriptions ───────────────────────────────────────
  @GetMapping("/webhooks")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<List<WebhookSubscription>> listWebhooks(@RequestParam UUID companyId) {
    return ResponseEntity.ok(service.listWebhookSubscriptions(companyId));
  }

  @GetMapping("/webhooks/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<WebhookSubscription> getWebhook(@PathVariable UUID id) {
    return ResponseEntity.ok(service.getWebhookSubscription(id));
  }

  @PostMapping("/webhooks")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<WebhookSubscription> createWebhook(@RequestBody WebhookSubscription sub) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.createWebhookSubscription(sub));
  }

  @PutMapping("/webhooks/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<WebhookSubscription> updateWebhook(@PathVariable UUID id, @RequestBody WebhookSubscription sub) {
    return ResponseEntity.ok(service.updateWebhookSubscription(id, sub));
  }

  @DeleteMapping("/webhooks/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<Void> deleteWebhook(@PathVariable UUID id) {
    service.deleteWebhookSubscription(id);
    return ResponseEntity.noContent().build();
  }

  // ─── Webhook Events ──────────────────────────────────────────────
  @GetMapping("/webhooks/{subscriptionId}/events")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<List<WebhookEvent>> listEvents(@PathVariable UUID subscriptionId) {
    return ResponseEntity.ok(service.listWebhookEvents(subscriptionId));
  }

  @PostMapping("/webhooks/{subscriptionId}/dispatch")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<WebhookEvent> dispatchEvent(
      @PathVariable UUID subscriptionId,
      @RequestParam String eventType,
      @RequestBody String payload) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(service.dispatchWebhookEvent(subscriptionId, eventType, payload));
  }

  @PostMapping("/webhooks/events/{eventId}/retry")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<WebhookEvent> retryEvent(@PathVariable UUID eventId) {
    return ResponseEntity.ok(service.retryWebhookEvent(eventId));
  }

  // ─── API Keys ────────────────────────────────────────────────────
  @GetMapping("/api-keys")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<List<ApiKey>> listApiKeys(@RequestParam UUID companyId) {
    return ResponseEntity.ok(service.listApiKeys(companyId));
  }

  @GetMapping("/api-keys/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<ApiKey> getApiKey(@PathVariable UUID id) {
    return ResponseEntity.ok(service.getApiKey(id));
  }

  @PostMapping("/api-keys")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<Map<String, Object>> createApiKey(@RequestBody ApiKey key) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.createApiKey(key));
  }

  @DeleteMapping("/api-keys/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<Void> revokeApiKey(@PathVariable UUID id) {
    service.revokeApiKey(id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/api-keys/validate")
  @PreAuthorize("permitAll")
  public ResponseEntity<Map<String, Boolean>> validateApiKey(@RequestBody Map<String, String> body) {
    String rawKey = body.getOrDefault("key", "");
    return ResponseEntity.ok(Map.of("valid", service.validateApiKey(rawKey)));
  }

  // ─── ERP Export ──────────────────────────────────────────────────
  @GetMapping("/erp/export")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
  public ResponseEntity<Map<String, Object>> exportErp(
      @RequestParam UUID companyId,
      @RequestParam(defaultValue = "json") String format) {
    String payload = service.exportErpPayload(companyId, format);
    return ResponseEntity.ok(Map.of("companyId", companyId, "format", format, "payload", payload));
  }

  // ─── Payroll CSV Export ──────────────────────────────────────────
  @GetMapping("/payroll/export-csv")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
  public ResponseEntity<String> exportPayrollCsv(
      @RequestParam UUID companyId,
      @RequestParam Integer month,
      @RequestParam Integer year) {
    String csv = service.exportPayrollCsv(companyId, month, year);
    return ResponseEntity.ok()
        .header("Content-Type", "text/csv")
        .header("Content-Disposition", "attachment; filename=payroll_" + month + "_" + year + ".csv")
        .body(csv);
  }

  // ─── Webhook Signature Verification (S9) ────────────────────────
  /**
   * Verify a webhook signature (S9 security test).
   * POST /api/v1/integrations/webhooks/verify
   * Body: { "payload": "...", "signature": "sha256=...", "secret": "..." }
   */
  @PostMapping("/webhooks/verify")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
  public ResponseEntity<Map<String, Object>> verifyWebhookSignature(@RequestBody Map<String, String> body) {
    String payload = body.get("payload");
    String signature = body.get("signature");
    String secret = body.get("secret");
    boolean valid = service.verifyWebhookSignature(payload, signature, secret);
    return ResponseEntity.ok(Map.of("valid", valid, "signature", signature != null ? signature : ""));
  }
}
