-- =====================================================
-- V2_4__profile_update_requests.sql (Phase 2.6)
-- Self-service profile update workflow
-- =====================================================
CREATE TABLE IF NOT EXISTS profile_update_requests (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id       UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  field_name        VARCHAR(60) NOT NULL,         -- phone | mobile | personalEmail | addressLine1 | addressLine2 | city | state | country | postalCode
  field_path        VARCHAR(60) NOT NULL,         -- EMPLOYEE | EMPLOYEE_CONTACT
  old_value         TEXT,
  new_value         TEXT NOT NULL,
  reason            TEXT,
  status            VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING | APPROVED | REJECTED | CANCELLED
  approver_id       UUID,
  approver_comments TEXT,
  approved_at       TIMESTAMP,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_pur_status CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED'))
);
CREATE INDEX IF NOT EXISTS idx_pur_employee  ON profile_update_requests(employee_id, status);
CREATE INDEX IF NOT EXISTS idx_pur_approver  ON profile_update_requests(approver_id, status);
CREATE INDEX IF NOT EXISTS idx_pur_pending   ON profile_update_requests(status) WHERE status = 'PENDING';

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.ess.profile_update', true, 'ESS employee profile-update requests with manager approval (Phase 2.6).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
