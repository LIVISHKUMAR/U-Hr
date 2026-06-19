-- =====================================================================
-- V1_2__audit_extended_rollback.sql
-- Drops the new columns added in V1_2 and removes the new indexes.
-- The legacy audit_logs columns (id, user_id, action, entity_type,
-- entity_id, old_values, new_values, ip_address, created_at) are
-- preserved.
-- =====================================================================

SET client_min_messages TO warning;

DROP INDEX IF EXISTS idx_audit_actor_username;
DROP INDEX IF EXISTS idx_audit_module;
DROP INDEX IF EXISTS idx_audit_outcome;
DROP INDEX IF EXISTS idx_audit_company;
DROP INDEX IF EXISTS idx_audit_request_id;
DROP INDEX IF EXISTS idx_audit_created_at_desc;

ALTER TABLE audit_logs
  DROP CONSTRAINT IF EXISTS ck_audit_outcome,
  DROP COLUMN IF EXISTS actor_username,
  DROP COLUMN IF EXISTS actor_role,
  DROP COLUMN IF EXISTS company_id,
  DROP COLUMN IF EXISTS module,
  DROP COLUMN IF EXISTS outcome,
  DROP COLUMN IF EXISTS http_method,
  DROP COLUMN IF EXISTS path,
  DROP COLUMN IF EXISTS request_id,
  DROP COLUMN IF EXISTS correlation_id,
  DROP COLUMN IF EXISTS duration_ms,
  DROP COLUMN IF EXISTS error_message,
  DROP COLUMN IF EXISTS user_agent,
  DROP COLUMN IF EXISTS changed_fields,
  DROP COLUMN IF EXISTS metadata;

-- Note: do NOT delete the feature flag row from feature_flags. Toggling
-- it back to false is sufficient to disable the extended pipeline.
