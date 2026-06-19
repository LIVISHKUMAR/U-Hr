-- V2_10__training_enhancements.sql
-- Formalizes training tables + feature flags

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.training',            true, 'Full training & development module (Phase 3.5).', 'GLOBAL'),
  ('feature.training.programs',   true, 'Training program management (Phase 3.5).', 'GLOBAL'),
  ('feature.training.courses',    true, 'LMS course library (Phase 3.5).', 'GLOBAL'),
  ('feature.training.nominations', true, 'Training nominations + completion tracking (Phase 3.5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

CREATE TABLE IF NOT EXISTS courses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    duration_hours INT,
    is_mandatory BOOLEAN DEFAULT false,
    content_url VARCHAR(500),
    company_id UUID NOT NULL,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_course_company ON courses(company_id);
CREATE INDEX IF NOT EXISTS idx_course_category ON courses(category);

CREATE TABLE IF NOT EXISTS course_skill_tags (
    course_id UUID REFERENCES courses(id) ON DELETE CASCADE,
    skill_tag VARCHAR(100)
);
CREATE INDEX IF NOT EXISTS idx_cst_course ON course_skill_tags(course_id);

CREATE TABLE IF NOT EXISTS training_programs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    mode VARCHAR(50) NOT NULL DEFAULT 'ONLINE',
    category VARCHAR(100),
    start_date DATE,
    end_date DATE,
    duration_hours INT,
    max_participants INT,
    budget NUMERIC(12,2),
    status VARCHAR(50) NOT NULL DEFAULT 'PLANNED',
    company_id UUID NOT NULL,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_tp_company ON training_programs(company_id);
CREATE INDEX IF NOT EXISTS idx_tp_status ON training_programs(status);

CREATE TABLE IF NOT EXISTS training_nominations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    program_id UUID NOT NULL REFERENCES training_programs(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'NOMINATED',
    score DOUBLE PRECISION,
    certificate_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_tn_program ON training_nominations(program_id);
CREATE INDEX IF NOT EXISTS idx_tn_employee ON training_nominations(employee_id);
CREATE INDEX IF NOT EXISTS idx_tn_status ON training_nominations(status);
