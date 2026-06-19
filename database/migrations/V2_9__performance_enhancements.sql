-- V2_9__performance_enhancements.sql
-- Formalizes performance tables + feedback + feature flags

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.performance',            true, 'Full performance management module (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.goals',      true, 'Goal/OKR tracking (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.appraisals', true, 'Appraisal cycles + reviews (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.feedback',   true, '360° feedback (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.competency', true, 'Competency assessment (Phase 3.4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- Appraisal cycles (formalize)
CREATE TABLE IF NOT EXISTS appraisal_cycles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID,
    name VARCHAR(255) NOT NULL,
    start_date DATE,
    end_date DATE,
    review_type VARCHAR(50) DEFAULT 'ANNUAL',
    status VARCHAR(50) DEFAULT 'PLANNED',
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_cycle_company ON appraisal_cycles(company_id);
CREATE INDEX IF NOT EXISTS idx_cycle_status ON appraisal_cycles(status);

-- Goals (formalize + add category, weight, score)
CREATE TABLE IF NOT EXISTS goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    cycle_id UUID,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    category VARCHAR(50) DEFAULT 'KRA',
    weight DOUBLE PRECISION DEFAULT 1.0,
    target_value VARCHAR(200),
    actual_value VARCHAR(200),
    score DOUBLE PRECISION,
    status VARCHAR(50) DEFAULT 'DRAFT',
    due_date DATE,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_goal_employee ON goals(employee_id);
CREATE INDEX IF NOT EXISTS idx_goal_cycle ON goals(cycle_id);
CREATE INDEX IF NOT EXISTS idx_goal_status ON goals(status);

-- Appraisals (formalize)
CREATE TABLE IF NOT EXISTS appraisals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    appraisal_cycle_id UUID NOT NULL,
    self_rating INT,
    manager_rating INT,
    hr_rating INT,
    final_rating INT,
    self_comment TEXT,
    manager_comment TEXT,
    hr_comment TEXT,
    status VARCHAR(50) DEFAULT 'PENDING_SELF',
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_appr_employee ON appraisals(employee_id);
CREATE INDEX IF NOT EXISTS idx_appr_cycle ON appraisals(appraisal_cycle_id);
CREATE INDEX IF NOT EXISTS idx_appr_status ON appraisals(status);

-- 360° feedback (new)
CREATE TABLE IF NOT EXISTS performance_feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    appraisal_id UUID,
    cycle_id UUID,
    reviewer_id UUID NOT NULL,
    reviewer_role VARCHAR(50) NOT NULL,
    relationship VARCHAR(50) DEFAULT 'PEER',
    strengths TEXT,
    improvements TEXT,
    comments TEXT,
    rating INT,
    submitted_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_fb_employee ON performance_feedback(employee_id);
CREATE INDEX IF NOT EXISTS idx_fb_appraisal ON performance_feedback(appraisal_id);
CREATE INDEX IF NOT EXISTS idx_fb_cycle ON performance_feedback(cycle_id);

-- Competencies (new)
CREATE TABLE IF NOT EXISTS competencies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50) DEFAULT 'TECHNICAL',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_comp_company ON competencies(company_id);

-- Employee competency assessments (new)
CREATE TABLE IF NOT EXISTS competency_assessments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    competency_id UUID NOT NULL,
    cycle_id UUID,
    self_rating INT,
    manager_rating INT,
    comments TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_ca_employee ON competency_assessments(employee_id);
CREATE INDEX IF NOT EXISTS idx_ca_competency ON competency_assessments(competency_id);
