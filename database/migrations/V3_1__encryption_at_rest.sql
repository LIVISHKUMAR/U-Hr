-- V3_1__encryption_at_rest.sql
-- Adds encrypted column variants for PII fields using pgcrypto.
-- All additive; no destructive changes.
-- Feature flag: feature.security.encryption (default OFF)

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ============================================================================
-- Encrypted PII columns (additive — original columns preserved)
-- ============================================================================
-- These columns store the encrypted version of sensitive PII data.
-- The application layer uses EncryptionService to encrypt/decrypt.
-- The original plaintext columns remain for backward compatibility.
-- Once feature.security.encryption is ON, the app reads from encrypted columns.

ALTER TABLE employees ADD COLUMN IF NOT EXISTS ssn_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS passport_number_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS national_id_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS personal_email_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS mobile_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS date_of_birth_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS blood_group_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS marital_status_encrypted bytea;

-- ============================================================================
-- Encryption key management
-- ============================================================================
CREATE TABLE IF NOT EXISTS encryption_keys (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    key_name        VARCHAR(100) NOT NULL UNIQUE,
    key_hash        VARCHAR(128) NOT NULL,
    algorithm       VARCHAR(50) NOT NULL DEFAULT 'AES-256-CBC',
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    rotated_at      TIMESTAMP,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100)
);

-- Seed a default encryption key placeholder (real key stored in env/Vault)
INSERT INTO encryption_keys (key_name, key_hash, algorithm, is_active, created_by)
VALUES ('default', 'placeholder-hash', 'AES-256-CBC', TRUE, 'system')
ON CONFLICT (key_name) DO NOTHING;

-- ============================================================================
-- Audit trail for encryption operations
-- ============================================================================
CREATE TABLE IF NOT EXISTS encryption_audit_log (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id     UUID NOT NULL,
    field_name      VARCHAR(100) NOT NULL,
    operation       VARCHAR(20) NOT NULL, -- ENCRYPT, DECRYPT, ROTATE
    key_name        VARCHAR(100) NOT NULL,
    performed_by    VARCHAR(100),
    performed_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_encryption_audit_employee ON encryption_audit_log(employee_id);
CREATE INDEX IF NOT EXISTS idx_encryption_audit_field ON encryption_audit_log(field_name);
CREATE INDEX IF NOT EXISTS idx_encryption_audit_performed_at ON encryption_audit_log(performed_at);

-- ============================================================================
-- Feature flag
-- ============================================================================
INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.security.encryption', 'Enable encryption at rest for PII fields', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;

INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.security.encryption.audit', 'Log all encryption/decryption operations', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;
