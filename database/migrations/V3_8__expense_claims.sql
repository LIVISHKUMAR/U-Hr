-- V3_8__expense_claims.sql
-- Expense claim requests with approval workflow.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flag: feature.expense.claims

CREATE TABLE IF NOT EXISTS expense_claims (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    claim_type VARCHAR(50) NOT NULL, -- TRAVEL, MEALS, OFFICE_SUPPLIES, SOFTWARE, HARDWARE, TRAINING, OTHER
    description TEXT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    receipt_url VARCHAR(500),
    expense_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT', -- DRAFT, PENDING, MANAGER_APPROVED, FINANCE_APPROVED, REIMBURSED, REJECTED
    manager_id UUID,
    manager_comments TEXT,
    manager_approved_at TIMESTAMP,
    finance_id UUID,
    finance_comments TEXT,
    finance_approved_at TIMESTAMP,
    reimbursement_date DATE,
    reimbursement_reference VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_expense_claims_company ON expense_claims(company_id);
CREATE INDEX IF NOT EXISTS idx_expense_claims_employee ON expense_claims(employee_id);
CREATE INDEX IF NOT EXISTS idx_expense_claims_status ON expense_claims(status);
CREATE INDEX IF NOT EXISTS idx_expense_claims_date ON expense_claims(expense_date);

CREATE TABLE IF NOT EXISTS expense_claim_attachments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    claim_id UUID NOT NULL REFERENCES expense_claims(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_type VARCHAR(50),
    file_size_bytes BIGINT,
    uploaded_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_expense_attachments_claim ON expense_claim_attachments(claim_id);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.expense.claims', false, 'Enable expense claim module (Phase 5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
