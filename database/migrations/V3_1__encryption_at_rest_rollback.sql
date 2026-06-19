-- V3_1__encryption_at_rest_rollback.sql
-- Removes encrypted columns and encryption infrastructure.

DROP TABLE IF EXISTS encryption_audit_log;
DROP TABLE IF EXISTS encryption_keys;

ALTER TABLE employees DROP COLUMN IF EXISTS ssn_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS passport_number_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS national_id_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS personal_email_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS mobile_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS date_of_birth_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS blood_group_encrypted;
ALTER TABLE employees DROP COLUMN IF EXISTS marital_status_encrypted;

DELETE FROM feature_flags WHERE flag_key IN (
    'feature.security.encryption',
    'feature.security.encryption.audit'
);
