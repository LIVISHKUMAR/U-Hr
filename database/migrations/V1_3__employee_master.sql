-- =====================================================================
-- V1_3__employee_master.sql
-- Phase 1.3 Employee Master & Organization Stabilization — additive.
--
-- This migration is fully backward compatible:
--   * The existing `employees` table is unchanged. All new tables link
--     back to it via employee_id.
--   * No existing column or index is dropped or modified.
--   * New tables are seeded as empty; existing employee data continues
--     to be served by the existing `employees` table.
--   * Phase 1.3 follow-up work (EmployeeService rewrite, duplicate
--     detection, org chart) reads from the new tables alongside the
--     legacy columns.
--
-- Tables created:
--   employee_personal_details  (1:1 with employees; PII)
--   employee_contact_details   (1:1 with employees; contact channels)
--   employee_job_details       (1:1 with employees; current snapshot)
--   employment_history         (1:N with employees; effective-dated audit)
--   reporting_lines            (1:N with employees; manager chain)
--   locations                  (1:N with companies; office / site)
--   legal_entities             (1:N with companies; subsidiary / branch)
--   teams                      (1:N with departments; squad / group)
--   job_titles                 (1:N with companies; canonical title list)
-- =====================================================================

SET client_min_messages TO warning;

-- ---------- employee_personal_details ----------------------------------
CREATE TABLE IF NOT EXISTS employee_personal_details (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL UNIQUE REFERENCES employees(id) ON DELETE CASCADE,
  date_of_birth       DATE,
  gender              VARCHAR(20),
  blood_group         VARCHAR(10),
  marital_status      VARCHAR(20),
  nationality         VARCHAR(100),
  place_of_birth      VARCHAR(150),
  passport_number     VARCHAR(50),
  passport_expiry     DATE,
  tax_id              VARCHAR(50),
  social_security_no  VARCHAR(50),
  emergency_contact_name     VARCHAR(150),
  emergency_contact_phone    VARCHAR(30),
  emergency_contact_relation VARCHAR(50),
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_emp_personal_dob ON employee_personal_details(date_of_birth);
CREATE INDEX IF NOT EXISTS idx_emp_personal_nat ON employee_personal_details(nationality);

-- ---------- employee_contact_details -----------------------------------
CREATE TABLE IF NOT EXISTS employee_contact_details (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL UNIQUE REFERENCES employees(id) ON DELETE CASCADE,
  personal_email      VARCHAR(255),
  work_email          VARCHAR(255),
  phone               VARCHAR(30),
  mobile              VARCHAR(30),
  alternate_phone     VARCHAR(30),
  address_line_1      VARCHAR(255),
  address_line_2      VARCHAR(255),
  city                VARCHAR(100),
  state               VARCHAR(100),
  postal_code         VARCHAR(20),
  country             VARCHAR(100),
  preferred_channel   VARCHAR(30) DEFAULT 'EMAIL',
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_emp_contact_email ON employee_contact_details(personal_email);
CREATE INDEX IF NOT EXISTS idx_emp_contact_mobile ON employee_contact_details(mobile);

-- ---------- employee_job_details (current snapshot) --------------------
CREATE TABLE IF NOT EXISTS employee_job_details (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL UNIQUE REFERENCES employees(id) ON DELETE CASCADE,
  position_id         UUID REFERENCES positions(id),
  department_id       UUID REFERENCES departments(id),
  job_title_id        UUID, -- FK to job_titles added below
  reporting_manager_id UUID REFERENCES employees(id),
  legal_entity_id     UUID, -- FK to legal_entities added below
  team_id             UUID, -- FK to teams added below
  location_id         UUID, -- FK to locations added below
  employment_type     VARCHAR(50),
  employment_status   VARCHAR(50) DEFAULT 'Active',
  work_mode           VARCHAR(50),
  date_of_joining     DATE,
  confirmation_date   DATE,
  probation_end_date  DATE,
  notice_period_days  INTEGER,
  effective_from      DATE NOT NULL DEFAULT CURRENT_DATE,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_emp_job_position  ON employee_job_details(position_id);
CREATE INDEX IF NOT EXISTS idx_emp_job_department ON employee_job_details(department_id);
CREATE INDEX IF NOT EXISTS idx_emp_job_manager   ON employee_job_details(reporting_manager_id);

-- ---------- employment_history (append-only audit of job changes) ------
CREATE TABLE IF NOT EXISTS employment_history (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  change_type         VARCHAR(40) NOT NULL,  -- HIRE | TRANSFER | PROMOTION | DEMOTION | SALARY_CHANGE | SEPARATION | STATUS_CHANGE
  effective_from      DATE NOT NULL,
  effective_to        DATE,
  position_id         UUID REFERENCES positions(id),
  department_id       UUID REFERENCES departments(id),
  job_title_id        UUID,
  reporting_manager_id UUID REFERENCES employees(id),
  location_id         UUID,
  employment_type     VARCHAR(50),
  employment_status   VARCHAR(50),
  work_mode           VARCHAR(50),
  reason              TEXT,
  approved_by         UUID REFERENCES employees(id),
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_emp_hist_employee  ON employment_history(employee_id, effective_from DESC);
CREATE INDEX IF NOT EXISTS idx_emp_hist_type      ON employment_history(change_type);

-- ---------- reporting_lines (1:N; primary + dotted-line managers) ------
CREATE TABLE IF NOT EXISTS reporting_lines (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  manager_id          UUID NOT NULL REFERENCES employees(id),
  line_type           VARCHAR(20) NOT NULL DEFAULT 'PRIMARY', -- PRIMARY | DOTTED | FUNCTIONAL | PROJECT
  effective_from      DATE NOT NULL DEFAULT CURRENT_DATE,
  effective_to        DATE,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_line_type CHECK (line_type IN ('PRIMARY', 'DOTTED', 'FUNCTIONAL', 'PROJECT'))
);
CREATE INDEX IF NOT EXISTS idx_rep_line_emp    ON reporting_lines(employee_id, effective_from DESC);
CREATE INDEX IF NOT EXISTS idx_rep_line_mgr    ON reporting_lines(manager_id, effective_from DESC);
-- An employee can have at most one PRIMARY line at a time
CREATE UNIQUE INDEX IF NOT EXISTS uk_rep_line_primary
  ON reporting_lines(employee_id)
  WHERE line_type = 'PRIMARY' AND effective_to IS NULL;

-- ---------- locations (office / site) ----------------------------------
CREATE TABLE IF NOT EXISTS locations (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id          UUID REFERENCES companies(id) ON DELETE CASCADE,
  name                VARCHAR(150) NOT NULL,
  code                VARCHAR(50),
  address_line_1      VARCHAR(255),
  address_line_2      VARCHAR(255),
  city                VARCHAR(100),
  state               VARCHAR(100),
  country             VARCHAR(100),
  postal_code         VARCHAR(20),
  timezone            VARCHAR(60),
  is_head_office      BOOLEAN NOT NULL DEFAULT false,
  is_active           BOOLEAN NOT NULL DEFAULT true,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_location_company ON locations(company_id);
CREATE INDEX IF NOT EXISTS idx_location_city    ON locations(city);

-- ---------- legal_entities (subsidiary / branch / division) ------------
CREATE TABLE IF NOT EXISTS legal_entities (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id          UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
  name                VARCHAR(255) NOT NULL,
  code                VARCHAR(50),
  registration_number VARCHAR(100),
  tax_id              VARCHAR(50),
  country             VARCHAR(100),
  is_active           BOOLEAN NOT NULL DEFAULT true,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_legal_entity_company ON legal_entities(company_id);

-- ---------- teams (squad / group within a department) ------------------
CREATE TABLE IF NOT EXISTS teams (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id          UUID REFERENCES companies(id) ON DELETE CASCADE,
  department_id       UUID REFERENCES departments(id) ON DELETE CASCADE,
  name                VARCHAR(150) NOT NULL,
  code                VARCHAR(50),
  description         TEXT,
  lead_id             UUID REFERENCES employees(id),
  is_active           BOOLEAN NOT NULL DEFAULT true,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_team_department ON teams(department_id);
CREATE INDEX IF NOT EXISTS idx_team_company    ON teams(company_id);

-- ---------- job_titles (canonical title list) --------------------------
CREATE TABLE IF NOT EXISTS job_titles (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id          UUID REFERENCES companies(id) ON DELETE CASCADE,
  title               VARCHAR(150) NOT NULL,
  code                VARCHAR(50),
  job_family          VARCHAR(80),
  job_level           INTEGER,
  description         TEXT,
  is_active           BOOLEAN NOT NULL DEFAULT true,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_job_title_company ON job_titles(company_id);
CREATE INDEX IF NOT EXISTS idx_job_title_family  ON job_titles(job_family);

-- Now that referenced tables exist, add the FK constraints on
-- employee_job_details that we left as plain UUIDs above.
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_emp_job_title') THEN
    ALTER TABLE employee_job_details
      ADD CONSTRAINT fk_emp_job_title FOREIGN KEY (job_title_id) REFERENCES job_titles(id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_emp_job_legal_entity') THEN
    ALTER TABLE employee_job_details
      ADD CONSTRAINT fk_emp_job_legal_entity FOREIGN KEY (legal_entity_id) REFERENCES legal_entities(id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_emp_job_team') THEN
    ALTER TABLE employee_job_details
      ADD CONSTRAINT fk_emp_job_team FOREIGN KEY (team_id) REFERENCES teams(id);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_emp_job_location') THEN
    ALTER TABLE employee_job_details
      ADD CONSTRAINT fk_emp_job_location FOREIGN KEY (location_id) REFERENCES locations(id);
  END IF;
END$$;
