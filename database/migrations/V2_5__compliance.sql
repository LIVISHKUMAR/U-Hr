-- =====================================================
-- V2_5__compliance.sql (Phase 2.7)
-- Retention policies (already added in V2_2), data export requests, data subject requests
-- =====================================================
CREATE TABLE IF NOT EXISTS data_export_requests (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  requested_by      UUID NOT NULL,                  -- employee who triggered export
  subject_employee_id UUID NOT NULL,                -- whose data is being exported
  export_type       VARCHAR(40) NOT NULL,           -- EMPLOYEE_FULL | PAYROLL | LEAVE | ATTENDANCE | CUSTOM
  status            VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING | APPROVED | REJECTED | COMPLETED | FAILED
  approver_id       UUID,
  approver_comments TEXT,
  storage_path      TEXT,                           -- download URL/path once generated
  requested_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  decided_at        TIMESTAMP,
  completed_at      TIMESTAMP,
  expires_at        TIMESTAMP,                      -- when the export file self-destructs
  CONSTRAINT chk_der_status CHECK (status IN ('PENDING','APPROVED','REJECTED','COMPLETED','FAILED'))
);
CREATE INDEX IF NOT EXISTS idx_der_subject  ON data_export_requests(subject_employee_id);
CREATE INDEX IF NOT EXISTS idx_der_approver ON data_export_requests(approver_id, status);
CREATE INDEX IF NOT EXISTS idx_der_pending  ON data_export_requests(status) WHERE status = 'PENDING';

CREATE TABLE IF NOT EXISTS data_subject_requests (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  subject_employee_id UUID NOT NULL,
  request_type      VARCHAR(40) NOT NULL,           -- ACCESS | RECTIFICATION | ERASURE | RESTRICTION | PORTABILITY
  description       TEXT,
  status            VARCHAR(20) NOT NULL DEFAULT 'OPEN',  -- OPEN | IN_PROGRESS | FULFILLED | REJECTED
  fulfilled_at      TIMESTAMP,
  fulfilled_by      UUID,
  notes             TEXT,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_dsr_type CHECK (request_type IN ('ACCESS','RECTIFICATION','ERASURE','RESTRICTION','PORTABILITY')),
  CONSTRAINT chk_dsr_status CHECK (status IN ('OPEN','IN_PROGRESS','FULFILLED','REJECTED'))
);
CREATE INDEX IF NOT EXISTS idx_dsr_subject  ON data_subject_requests(subject_employee_id, status);
CREATE INDEX IF NOT EXISTS idx_dsr_status   ON data_subject_requests(status);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.compliance.export',   true, 'Data export requests with HR approval (Phase 2.7).', 'GLOBAL'),
  ('feature.compliance.dsr',      true, 'GDPR-style data subject requests (Phase 2.7).', 'GLOBAL'),
  ('feature.compliance.retention',true, 'Retention policy enforcement (Phase 2.7).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
