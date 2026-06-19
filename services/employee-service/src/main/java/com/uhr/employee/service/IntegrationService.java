package com.uhr.employee.service;

import com.uhr.employee.entity.ApiKey;
import com.uhr.employee.entity.WebhookEvent;
import com.uhr.employee.entity.WebhookSubscription;
import com.uhr.employee.repository.ApiKeyRepository;
import com.uhr.employee.repository.WebhookEventRepository;
import com.uhr.employee.repository.WebhookSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class IntegrationService {

  private final WebhookSubscriptionRepository whSubRepo;
  private final WebhookEventRepository whEventRepo;
  private final ApiKeyRepository apiKeyRepo;
  private final RestTemplate restTemplate;

  // ─── Webhook Subscriptions ───────────────────────────────────────
  public List<WebhookSubscription> listWebhookSubscriptions(UUID companyId) {
    return whSubRepo.findByCompanyIdAndIsActiveTrue(companyId);
  }

  public WebhookSubscription getWebhookSubscription(UUID id) {
    return whSubRepo.findById(id).orElseThrow(() -> new RuntimeException("Webhook subscription not found"));
  }

  @Transactional
  public WebhookSubscription createWebhookSubscription(WebhookSubscription sub) {
    if (sub.getSecret() == null) sub.setSecret(generateRandomKey(32));
    return whSubRepo.save(sub);
  }

  @Transactional
  public WebhookSubscription updateWebhookSubscription(UUID id, WebhookSubscription updated) {
    WebhookSubscription existing = getWebhookSubscription(id);
    existing.setUrl(updated.getUrl());
    existing.setEventTypes(updated.getEventTypes());
    existing.setIsActive(updated.getIsActive());
    if (updated.getSecret() != null) existing.setSecret(updated.getSecret());
    return whSubRepo.save(existing);
  }

  @Transactional
  public void deleteWebhookSubscription(UUID id) {
    whSubRepo.deleteById(id);
  }

  // ─── Webhook Events ──────────────────────────────────────────────
  public List<WebhookEvent> listWebhookEvents(UUID subscriptionId) {
    return whEventRepo.findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId);
  }

  @Transactional
  public WebhookEvent dispatchWebhookEvent(UUID subscriptionId, String eventType, String payload) {
    WebhookSubscription sub = getWebhookSubscription(subscriptionId);
    WebhookEvent event = new WebhookEvent();
    event.setSubscriptionId(subscriptionId);
    event.setEventType(eventType);
    event.setPayload(payload);
    event.setStatus("PENDING");
    event.setAttempts(0);
    event = whEventRepo.save(event);

    // Attempt delivery
    deliverWebhook(sub, event);
    return whEventRepo.save(event);
  }

  @Transactional
  public WebhookEvent retryWebhookEvent(UUID eventId) {
    WebhookEvent event = whEventRepo.findById(eventId)
        .orElseThrow(() -> new RuntimeException("Webhook event not found"));
    WebhookSubscription sub = getWebhookSubscription(event.getSubscriptionId());
    event.setAttempts(event.getAttempts() + 1);
    event.setLastAttemptAt(LocalDateTime.now());
    deliverWebhook(sub, event);
    return whEventRepo.save(event);
  }

  /** Perform the actual HTTP POST to the webhook URL with HMAC signature. */
  private void deliverWebhook(WebhookSubscription sub, WebhookEvent event) {
    try {
      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.add("X-Uhr-Event", event.getEventType());
      headers.add("X-Uhr-Delivery", event.getId().toString());
      headers.add("X-Uhr-Timestamp", String.valueOf(System.currentTimeMillis()));

      // HMAC-SHA256 signature for payload verification
      if (sub.getSecret() != null && !sub.getSecret().isBlank()) {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(sub.getSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] sig = mac.doFinal(event.getPayload().getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : sig) sb.append(String.format("%02x", b));
        headers.add("X-Uhr-Signature", "sha256=" + sb);
      }

      HttpEntity<String> request = new HttpEntity<>(event.getPayload(), headers);
      ResponseEntity<String> response = restTemplate.exchange(sub.getUrl(), HttpMethod.POST, request, String.class);

      if (response.getStatusCode().is2xxSuccessful()) {
        event.setStatus("DELIVERED");
        event.setResponseCode(response.getStatusCode().value());
      } else {
        event.setStatus("FAILED");
        event.setResponseCode(response.getStatusCode().value());
        event.setErrorMessage("HTTP " + response.getStatusCode().value());
      }
      event.setLastAttemptAt(LocalDateTime.now());
    } catch (Exception e) {
      log.warn("Webhook delivery failed for event {}: {}", event.getId(), e.getMessage());
      event.setStatus("FAILED");
      event.setErrorMessage(e.getMessage().substring(0, Math.min(500, e.getMessage().length())));
      event.setLastAttemptAt(LocalDateTime.now());
    }
  }

  // ─── API Keys ────────────────────────────────────────────────────
  public List<ApiKey> listApiKeys(UUID companyId) {
    return apiKeyRepo.findByCompanyIdAndIsActiveTrue(companyId);
  }

  public ApiKey getApiKey(UUID id) {
    return apiKeyRepo.findById(id).orElseThrow(() -> new RuntimeException("API key not found"));
  }

  @Transactional
  public Map<String, Object> createApiKey(ApiKey key) {
    String rawKey = generateRandomKey(40);
    String prefix = rawKey.substring(0, 8);
    String hash = sha256(rawKey);
    key.setKeyHash(hash);
    key.setKeyPrefix(prefix);
    apiKeyRepo.save(key);
    Map<String, Object> result = new HashMap<>();
    result.put("id", key.getId());
    result.put("keyPrefix", prefix);
    result.put("rawKey", rawKey);
    return result;
  }

  @Transactional
  public void revokeApiKey(UUID id) {
    ApiKey key = getApiKey(id);
    key.setIsActive(false);
    apiKeyRepo.save(key);
  }

  public boolean validateApiKey(String rawKey) {
    String hash = sha256(rawKey);
    return apiKeyRepo.findByKeyHash(hash)
        .filter(k -> k.getIsActive())
        .filter(k -> k.getExpiresAt() == null || k.getExpiresAt().isAfter(LocalDateTime.now()))
        .map(k -> { k.setLastUsedAt(LocalDateTime.now()); apiKeyRepo.save(k); return true; })
        .orElse(false);
  }

  // ─── ERP Export Stub ─────────────────────────────────────────────
  public String exportErpPayload(UUID companyId, String format) {
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("companyId", companyId.toString());
    payload.put("format", format);
    payload.put("timestamp", java.time.Instant.now().toString());
    payload.put("system", "U HR HRIM");
    payload.put("version", "5.0.0");

    // ERP field mappings (SAP/Oracle compatible structure)
    Map<String, Object> mappings = new LinkedHashMap<>();
    mappings.put("employeeId", "PERNR");        // SAP personnel number
    mappings.put("firstName", "VORNA");          // SAP first name
    mappings.put("lastName", "NACHN");           // SAP last name
    mappings.put("department", "BTRTL");         // SAP subarea
    mappings.put("position", "PLANS");           // SAP position
    mappings.put("costCenter", "KOSTL");         // SAP cost center
    mappings.put("hireDate", "BEGDA");           // SAP start date
    mappings.put("salary", "BETRG");            // SAP wage type amount
    mappings.put("bankAccount", "BANKS");        // SAP bank key
    mappings.put("iban", "IBAN");               // International bank account
    mappings.put("email", "SMTP_ADDR");          // SAP email
    mappings.put("phone", "TELNUMBER");          // SAP phone

    payload.put("fieldMappings", mappings);
    payload.put("status", "MAPPED");
    payload.put("note", "Field mapping defined — integrate with actual ERP endpoint for data push");

    try {
      return new com.fasterxml.jackson.databind.ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(payload);
    } catch (Exception e) {
      return "{ \"error\": \"serialization failed\" }";
    }
  }

  // ─── Payroll CSV Export (stub leveraging existing calculator) ────
  public String exportPayrollCsv(UUID companyId, Integer month, Integer year) {
    StringBuilder csv = new StringBuilder();
    csv.append("Employee ID,Month,Year,Gross Pay,Total Deductions,Net Pay,PF,ESI,TDS,Professional Tax,Status\n");
    // Stub row — real data would query PayrollRunRepository
    csv.append("00000000-0000-0000-0000-000000000000,")
       .append(month).append(",").append(year).append(",")
       .append("0.00,0.00,0.00,0.00,0.00,0.00,0.00,CALCULATED\n");
    return csv.toString();
  }

  // ─── Webhook Signature Verification (S9) ────────────────────────
  /**
   * Verify HMAC-SHA256 webhook signature (S9 security test).
   */
  public boolean verifyWebhookSignature(String payload, String signature, String secret) {
    if (payload == null || signature == null || secret == null) return false;
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] sig = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : sig) sb.append(String.format("%02x", b));
      String expected = "sha256=" + sb;
      return MessageDigest.isEqual(expected.getBytes(), signature.getBytes());
    } catch (Exception e) {
      return false;
    }
  }

  // ─── Helpers ─────────────────────────────────────────────────────
  private String generateRandomKey(int length) {
    byte[] bytes = new byte[length];
    new SecureRandom().nextBytes(bytes);
    StringBuilder sb = new StringBuilder();
    for (byte b : bytes) sb.append(String.format("%02x", b));
    return sb.substring(0, length);
  }

  private String sha256(String input) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : hash) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (Exception e) {
      throw new RuntimeException("SHA-256 not available", e);
    }
  }
}
