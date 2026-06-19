-- V2_8__separation_enhancements.sql
-- Formalizes separation tables + final_settlement + feature flags

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.separation',           true, 'Full separation/offboarding module (Phase 3.3).', 'GLOBAL'),
  ('feature.separation.fnf',       true, 'Final settlement calculation (Phase 3.3).', 'GLOBAL'),
  ('feature.separation.clearance', true, 'Department-wise clearance checklist (Phase 3.3).', 'GLOBAL'),
  ('feature.separation.exit_interview', true, 'Exit interview recording (Phase 3.3).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

CREATE TABLE IF NOT EXISTS separations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    company_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    reason TEXT,
    notice_period_start DATE,
    notice_period_end DATE,
    last_working_day DATE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    is_notice_period_buyout BOOLEAN DEFAULT false,
    buyout_amount DOUBLE PRECISION DEFAULT 0,
    initiated_by VARCHAR(100),
    approved_by VARCHAR(100),
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sep_employee ON separations(employee_id);
CREATE INDEX IF NOT EXISTS idx_sep_company ON separations(company_id);
CREATE INDEX IF NOT EXISTS idx_sep_status ON separations(status);

CREATE TABLE IF NOT EXISTS clearance_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    separation_id UUID NOT NULL REFERENCES separations(id) ON DELETE CASCADE,
    department VARCHAR(100) NOT NULL,
    task VARCHAR(200) NOT NULL,
    is_completed BOOLEAN DEFAULT false,
    completed_by UUID,
    completed_at DATE,
    notes TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_clearance_sep ON clearance_items(separation_id);

CREATE TABLE IF NOT EXISTS exit_interviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    separation_id UUID NOT NULL REFERENCES separations(id) ON DELETE CASCADE,
    responses TEXT,
    conducted_by UUID,
    conducted_at TIMESTAMP,
    overall_feedback TEXT,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_exit_sep ON exit_interviews(separation_id);

CREATE TABLE IF NOT EXISTS final_settlements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    separation_id UUID NOT NULL REFERENCES separations(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL,
    company_id UUID NOT NULL,
    last_working_day DATE,
    notice_period_days INT DEFAULT 0,
    unpaid_leave_days INT DEFAULT 0,
    earned_leave_encashment DOUBLE PRECISION DEFAULT 0,
    gratuity_amount DOUBLE PRECISION DEFAULT 0,
    pf_balance DOUBLE PRECISION DEFAULT 0,
    bonus_amount DOUBLE PRECISION DEFAULT 0,
    deductions DOUBLE PRECISION DEFAULT 0,
    net_amount DOUBLE PRECISION DEFAULT 0,
    status VARCHAR(50) DEFAULT 'DRAFT',
    calculated_at TIMESTAMP,
    approved_at TIMESTAMP,
    paid_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_fnf_sep ON final_settlements(separation_id);
CREATE INDEX IF NOT EXISTS idx_fnf_employee ON final_settlements(employee_id);
