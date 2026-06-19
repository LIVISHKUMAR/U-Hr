-- V4_1__employee_of_the_month.sql
-- Employee of the Month recognition and bonus system

-- Employee of the Month table
CREATE TABLE IF NOT EXISTS employee_of_the_month (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    employee_id UUID NOT NULL REFERENCES employees(id),
    award_month INTEGER NOT NULL,
    award_year INTEGER NOT NULL,
    bonus_type VARCHAR(20) NOT NULL, -- FIXED, PERCENTAGE
    bonus_amount DECIMAL(12,2),
    bonus_percentage DECIMAL(5,2),
    calculated_bonus DECIMAL(12,2) NOT NULL,
    is_taxable BOOLEAN NOT NULL DEFAULT true,
    reason TEXT,
    selected_by UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, REVOKED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_eotm UNIQUE (company_id, award_month, award_year)
);
CREATE INDEX IF NOT EXISTS idx_eotm_company ON employee_of_the_month(company_id);
CREATE INDEX IF NOT EXISTS idx_eotm_employee ON employee_of_the_month(employee_id);
CREATE INDEX IF NOT EXISTS idx_eotm_period ON employee_of_the_month(award_month, award_year);
CREATE INDEX IF NOT EXISTS idx_eotm_status ON employee_of_the_month(status);

-- Add EOTM bonus column to payroll_runs
ALTER TABLE payroll_runs ADD COLUMN IF NOT EXISTS eotm_bonus DECIMAL(12,2) DEFAULT 0;

-- Feature flag for EOTM
INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.payroll.eotm', true, 'Enable Employee of the Month recognition and bonus (Phase 5.1).', 'GLOBAL'),
  ('feature.payroll.eotm.payslip', true, 'Show EOTM bonus on payslip (Phase 5.1).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
