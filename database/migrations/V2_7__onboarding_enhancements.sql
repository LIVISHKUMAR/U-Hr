-- V2_7__onboarding_enhancements.sql
-- Formalizes onboarding tables + task_templates + feature flags

-- Feature flags
INSERT INTO feature_flags (key, description, enabled) VALUES
  ('feature.onboarding', 'Enable full onboarding module', true),
  ('feature.onboarding.task_templates', 'Enable configurable onboarding task templates', true),
  ('feature.onboarding.checklist', 'Enable employee-facing onboarding checklist', true)
ON CONFLICT (key) DO NOTHING;

-- Onboarding records (formalize the auto-created table)
CREATE TABLE IF NOT EXISTS onboarding_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    company_id UUID NOT NULL,
    stage VARCHAR(50) DEFAULT 'PRE_JOINING',
    joining_date DATE,
    employment_type VARCHAR(50),
    work_location VARCHAR(100),
    reporting_manager_id VARCHAR(100),
    hr_partner_id VARCHAR(100),
    buddy_id VARCHAR(100),
    documents_submitted BOOLEAN DEFAULT false,
    background_verification_done BOOLEAN DEFAULT false,
    equipment_assigned BOOLEAN DEFAULT false,
    access_granted BOOLEAN DEFAULT false,
    policy_acknowledged BOOLEAN DEFAULT false,
    orientation_completed BOOLEAN DEFAULT false,
    probation_start_date DATE,
    probation_end_date DATE,
    probation_status VARCHAR(50),
    confirmation_date DATE,
    status VARCHAR(50) DEFAULT 'PRE_JOINING',
    notes TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_onboarding_emp ON onboarding_records(employee_id);
CREATE INDEX IF NOT EXISTS idx_onboarding_company ON onboarding_records(company_id);
CREATE INDEX IF NOT EXISTS idx_onboarding_status ON onboarding_records(status);
CREATE INDEX IF NOT EXISTS idx_onboarding_stage ON onboarding_records(stage);

-- Onboarding tasks (formalize + add template reference)
CREATE TABLE IF NOT EXISTS onboarding_tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    onboarding_record_id UUID NOT NULL REFERENCES onboarding_records(id) ON DELETE CASCADE,
    template_id UUID,
    task_name VARCHAR(200) NOT NULL,
    assigned_to VARCHAR(100),
    department VARCHAR(100),
    due_date DATE,
    completed_date DATE,
    status VARCHAR(50) DEFAULT 'PENDING',
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    notes TEXT,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_onb_tasks_record ON onboarding_tasks(onboarding_record_id);
CREATE INDEX IF NOT EXISTS idx_onb_tasks_status ON onboarding_tasks(status);
CREATE INDEX IF NOT EXISTS idx_onb_tasks_assigned ON onboarding_tasks(assigned_to);

-- Onboarding documents (formalize)
CREATE TABLE IF NOT EXISTS onboarding_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    onboarding_record_id UUID NOT NULL REFERENCES onboarding_records(id) ON DELETE CASCADE,
    document_type VARCHAR(100) NOT NULL,
    document_name VARCHAR(200),
    file_path VARCHAR(500),
    verification_status VARCHAR(50) DEFAULT 'PENDING',
    verified_by VARCHAR(100),
    verified_at TIMESTAMP,
    remarks TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_onb_docs_record ON onboarding_documents(onboarding_record_id);
CREATE INDEX IF NOT EXISTS idx_onb_docs_status ON onboarding_documents(verification_status);

-- Onboarding task templates (new — configurable checklists per stage)
CREATE TABLE IF NOT EXISTS onboarding_task_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    stage VARCHAR(50) NOT NULL DEFAULT 'PRE_JOINING',
    department VARCHAR(100),
    assigned_role VARCHAR(100),
    default_due_days INT DEFAULT 7,
    sort_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_onb_tmpl_company ON onboarding_task_templates(company_id);
CREATE INDEX IF NOT EXISTS idx_onb_tmpl_stage ON onboarding_task_templates(stage);
CREATE INDEX IF NOT EXISTS idx_onb_tmpl_active ON onboarding_task_templates(is_active);
