-- =====================================================================
-- V1_2__audit_extended.sql
-- Phase 1.2 Audit Logging — extends audit_logs with structured fields
-- required for the new audit pipeline (see docs/audit.md).
--
-- This migration is fully backward compatible:
--   * All new columns are NULLABLE so existing rows remain valid.
--   * Behaviour change is gated by feature flag `feature.audit.extended`
--     (seeded as DISABLED). Toggle via /api/v1/feature-flags/feature.audit.extended.
--   * No existing indexes are dropped.
-- =====================================================================

SET client_min_messages TO warning;

ALTER TABLE audit_logs
  ADD COLUMN IF NOT EXISTS actor_username   VARCHAR(150),
  ADD COLUMN IF NOT EXISTS actor_role       VARCHAR(80),
  ADD COLUMN IF NOT EXISTS company_id       UUID REFERENCES companies(id),
  ADD COLUMN IF NOT EXISTS module           VARCHAR(80),
  ADD COLUMN IF NOT EXISTS outcome          VARCHAR(20),         -- SUCCESS | FAILURE | DENIED
  ADD COLUMN IF NOT EXISTS http_method      VARCHAR(10),
  ADD COLUMN IF NOT EXISTS path             VARCHAR(500),
  ADD COLUMN IF NOT EXISTS request_id       VARCHAR(64),
  ADD COLUMN IF NOT EXISTS correlation_id   VARCHAR(64),
  ADD COLUMN IF NOT EXISTS duration_ms      BIGINT,
  ADD COLUMN IF NOT EXISTS error_message    TEXT,
  ADD COLUMN IF NOT EXISTS user_agent       VARCHAR(500),
  ADD COLUMN IF NOT EXISTS changed_fields   JSONB,
  ADD COLUMN IF NOT EXISTS metadata         JSONB;

-- Outcome validation (additive constraint; safe for existing NULL rows)
DO $$
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM pg_constraint WHERE conname = 'ck_audit_outcome'
  ) THEN
    ALTER TABLE audit_logs
      ADD CONSTRAINT ck_audit_outcome
      CHECK (outcome IS NULL OR outcome IN ('SUCCESS', 'FAILURE', 'DENIED'));
  END IF;
END$$;

-- Extra indexes to support the new query patterns
CREATE INDEX IF NOT EXISTS idx_audit_actor_username ON audit_logs(actor_username);
CREATE INDEX IF NOT EXISTS idx_audit_module          ON audit_logs(module);
CREATE INDEX IF NOT EXISTS idx_audit_outcome         ON audit_logs(outcome);
CREATE INDEX IF NOT EXISTS idx_audit_company         ON audit_logs(company_id);
CREATE INDEX IF NOT EXISTS idx_audit_request_id      ON audit_logs(request_id);
CREATE INDEX IF NOT EXISTS idx_audit_created_at_desc ON audit_logs(created_at DESC);

-- Promote the flag default to be readable in any environment
INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.audit.extended', false, 'Extended audit logging: @Auditable annotation + structured audit_logs rows.', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
