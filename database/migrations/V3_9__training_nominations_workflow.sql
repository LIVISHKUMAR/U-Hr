-- V3_9__training_nominations_workflow.sql
-- Training nomination approval workflow.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flag: feature.training.nominations

CREATE TABLE IF NOT EXISTS training_nominations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    program_id UUID NOT NULL,
    nominated_by UUID,
    nomination_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'NOMINATED', -- NOMINATED, MANAGER_APPROVED, LND_APPROVED, ENROLLED, COMPLETED, REJECTED, CANCELLED
    manager_id UUID,
    manager_comments TEXT,
    manager_approved_at TIMESTAMP,
    lnd_id UUID,
    lnd_comments TEXT,
    lnd_approved_at TIMESTAMP,
    enrollment_date TIMESTAMP,
    completion_date TIMESTAMP,
    score DECIMAL(5,2),
    certificate_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_training_nominations_company ON training_nominations(company_id);
CREATE INDEX IF NOT EXISTS idx_training_nominations_employee ON training_nominations(employee_id);
CREATE INDEX IF NOT EXISTS idx_training_nominations_program ON training_nominations(program_id);
CREATE INDEX IF NOT EXISTS idx_training_nominations_status ON training_nominations(status);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.training.nominations', false, 'Enable training nomination approval workflow (Phase 5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
