package com.uhr.employee.service;

import com.uhr.employee.entity.EncryptionAuditLog;
import com.uhr.employee.repository.EncryptionAuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EncryptionService {

    private final EncryptionAuditLogRepository auditRepo;

    @Value("${feature.security.encryption:true}")
    private boolean enabled;

    @Value("${encryption.key:default-encryption-key-for-dev}")
    private String encryptionKey;

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final int IV_LENGTH = 16;

    public boolean isEnabled() { return enabled; }

    @Transactional
    public byte[] encrypt(String plaintext) {
        if (!enabled) throw new RuntimeException("Encryption feature is disabled");
        try {
            byte[] keyBytes = deriveKeyBytes(encryptionKey);
            SecretKey key = new SecretKeySpec(keyBytes, "AES");
            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
            byte[] encrypted = cipher.doFinal(plaintext.getBytes("UTF-8"));

            byte[] result = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, result, 0, iv.length);
            System.arraycopy(encrypted, 0, result, iv.length, encrypted.length);

            audit("ENCRYPT", null, null, null, "SUCCESS",
                    "Encrypted " + plaintext.length() + " chars");
            return result;
        } catch (Exception e) {
            audit("ENCRYPT", null, null, null, "FAILED", e.getMessage());
            throw new RuntimeException("Encryption failed", e);
        }
    }

    @Transactional
    public String decrypt(byte[] ciphertext) {
        if (!enabled) throw new RuntimeException("Encryption feature is disabled");
        try {
            byte[] keyBytes = deriveKeyBytes(encryptionKey);
            SecretKey key = new SecretKeySpec(keyBytes, "AES");

            byte[] iv = new byte[IV_LENGTH];
            byte[] encrypted = new byte[ciphertext.length - IV_LENGTH];
            System.arraycopy(ciphertext, 0, iv, 0, IV_LENGTH);
            System.arraycopy(ciphertext, IV_LENGTH, encrypted, 0, encrypted.length);

            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
            byte[] decrypted = cipher.doFinal(encrypted);

            audit("DECRYPT", null, null, null, "SUCCESS",
                    "Decrypted " + decrypted.length + " bytes");
            return new String(decrypted, "UTF-8");
        } catch (Exception e) {
            audit("DECRYPT", null, null, null, "FAILED", e.getMessage());
            throw new RuntimeException("Decryption failed", e);
        }
    }

    public String encryptToBase64(String plaintext) {
        return Base64.getEncoder().encodeToString(encrypt(plaintext));
    }

    public String decryptFromBase64(String base64Ciphertext) {
        return decrypt(Base64.getDecoder().decode(base64Ciphertext));
    }

    private byte[] deriveKeyBytes(String keyStr) {
        byte[] keyBytes = keyStr.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] padded = new byte[32];
        System.arraycopy(keyBytes, 0, padded, 0, Math.min(keyBytes.length, 32));
        return padded;
    }

    public static SecretKey generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        return keyGen.generateKey();
    }

    private void audit(String operation, String entityType, UUID entityId,
                       UUID performedBy, String status, String details) {
        EncryptionAuditLog logEntry = new EncryptionAuditLog();
        logEntry.setOperation(operation);
        logEntry.setEntityType(entityType);
        logEntry.setEntityId(entityId);
        logEntry.setPerformedBy(performedBy);
        logEntry.setStatus(status);
        logEntry.setDetails(details);
        auditRepo.save(logEntry);
        log.info("Encryption audit: {} - {} - {}", operation, status, details);
    }
}
