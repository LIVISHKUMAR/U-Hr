package com.uhr.employee.controller;

import com.uhr.employee.service.EncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/encryption")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN')")
public class EncryptionController {

    private final EncryptionService encryptionService;

    /**
     * Verify encryption at rest (S10 security test).
     * Encrypts a test value and decrypts it, verifying round-trip integrity.
     */
    @GetMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyEncryption() {
        String testValue = "PII-TEST-" + System.currentTimeMillis();
        try {
            byte[] encrypted = encryptionService.encrypt(testValue);
            String decrypted = encryptionService.decrypt(encrypted);
            boolean matches = testValue.equals(decrypted);
            return ResponseEntity.ok(Map.of(
                "status", matches ? "PASS" : "FAIL",
                "algorithm", "AES-256-CBC",
                "testValue", testValue,
                "encryptedLength", encrypted.length,
                "decryptedValue", decrypted,
                "roundTrip", matches
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "status", "ERROR",
                "error", e.getMessage()
            ));
        }
    }

    /**
     * Check encryption feature flag status.
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> encryptionStatus() {
        return ResponseEntity.ok(Map.of(
            "featureFlag", "feature.security.encryption",
            "enabled", encryptionService.isEnabled(),
            "algorithm", "AES-256-CBC"
        ));
    }
}
