-- U Hr HRIM System - Complete Database Schema
SET client_min_messages TO warning;

-- Required for gen_random_uuid()
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Organizations
CREATE TABLE IF NOT EXISTS companies (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(255) NOT NULL,
  code VARCHAR(50) UNIQUE NOT NULL,
  registration_number VARCHAR(100),
  logo_url VARCHAR(500),
  address JSONB,
  settings JSONB,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Departments
CREATE TABLE IF NOT EXISTS departments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  name VARCHAR(255) NOT NULL,
  code VARCHAR(50),
  parent_id UUID REFERENCES departments(id),
  head_id UUID,
  cost_center VARCHAR(100),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_dept_company ON departments(company_id);

-- Positions
CREATE TABLE IF NOT EXISTS positions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  department_id UUID REFERENCES departments(id),
  title VARCHAR(255) NOT NULL,
  grade VARCHAR(50),
  level INTEGER,
  description TEXT,
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Employees
CREATE TABLE IF NOT EXISTS employees (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  employee_id VARCHAR(50) UNIQUE NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  middle_name VARCHAR(100),
  last_name VARCHAR(100) NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  personal_email VARCHAR(255),
  phone VARCHAR(20),
  mobile VARCHAR(20),
  date_of_birth DATE,
  gender VARCHAR(20),
  blood_group VARCHAR(10),
  marital_status VARCHAR(20),
  nationality VARCHAR(100),
  photograph_url VARCHAR(500),
  position_id UUID REFERENCES positions(id),
  department_id UUID REFERENCES departments(id),
  reporting_manager_id UUID REFERENCES employees(id),
  employment_type VARCHAR(50),
  employment_status VARCHAR(50) DEFAULT 'Active',
  date_of_joining DATE,
  confirmation_date DATE,
  probation_end_date DATE,
  location_id UUID,
  work_mode VARCHAR(50),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_emp_company ON employees(company_id);
CREATE INDEX idx_emp_dept ON employees(department_id);
CREATE INDEX idx_emp_manager ON employees(reporting_manager_id);

-- Attendance
CREATE TABLE IF NOT EXISTS attendance_records (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id UUID REFERENCES employees(id),
  work_date DATE NOT NULL,
  check_in TIMESTAMP,
  check_out TIMESTAMP,
  work_hours DECIMAL(5,2),
  overtime_hours DECIMAL(5,2),
  status VARCHAR(50),
  source VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_att_emp_date ON attendance_records(employee_id, work_date);

-- Shifts
CREATE TABLE IF NOT EXISTS shifts (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  name VARCHAR(100) NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  grace_minutes INTEGER DEFAULT 0,
  is_night_shift BOOLEAN DEFAULT false
);

-- Leave types & balances & applications
CREATE TABLE IF NOT EXISTS leave_types (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  name VARCHAR(100) NOT NULL,
  code VARCHAR(50),
  category VARCHAR(50),
  is_paid BOOLEAN DEFAULT true,
  accrual_frequency VARCHAR(50),
  accrual_days INTEGER,
  is_active BOOLEAN DEFAULT true
);
CREATE TABLE IF NOT EXISTS leave_balances (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id UUID REFERENCES employees(id),
  leave_type_id UUID REFERENCES leave_types(id),
  year INTEGER NOT NULL,
  opening_balance DECIMAL(5,2),
  accrued DECIMAL(5,2),
  taken DECIMAL(5,2),
  balance DECIMAL(5,2)
);
CREATE TABLE IF NOT EXISTS leave_applications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id UUID REFERENCES employees(id),
  leave_type_id UUID REFERENCES leave_types(id),
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  total_days DECIMAL(5,2),
  reason TEXT,
  status VARCHAR(50) DEFAULT 'PENDING',
  approver_id UUID REFERENCES employees(id),
  approved_date TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Salary structures & payroll
CREATE TABLE IF NOT EXISTS salary_structures (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  name VARCHAR(255) NOT NULL,
  description TEXT,
  is_active BOOLEAN DEFAULT true
);
CREATE TABLE IF NOT EXISTS salary_components (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  structure_id UUID REFERENCES salary_structures(id),
  component_type VARCHAR(50) NOT NULL,
  name VARCHAR(100) NOT NULL,
  calculation_type VARCHAR(50),
  percentage DECIMAL(5,2),
  fixed_amount DECIMAL(10,2),
  is_taxable BOOLEAN DEFAULT true
);
CREATE TABLE IF NOT EXISTS payroll_runs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  employee_id UUID REFERENCES employees(id),
  period_start DATE NOT NULL,
  period_end DATE NOT NULL,
  gross_salary DECIMAL(12,2),
  total_deductions DECIMAL(12,2),
  net_pay DECIMAL(12,2),
  status VARCHAR(50) DEFAULT 'DRAFT',
  locked_at TIMESTAMP
);

-- Recruitment
CREATE TABLE IF NOT EXISTS job_requisitions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  department_id UUID REFERENCES departments(id),
  position_id UUID REFERENCES positions(id),
  title VARCHAR(255) NOT NULL,
  description TEXT,
  vacancies INTEGER DEFAULT 1,
  status VARCHAR(50) DEFAULT 'OPEN',
  posted_date DATE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS candidates (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  requisition_id UUID REFERENCES job_requisitions(id),
  first_name VARCHAR(100) NOT NULL,
  email VARCHAR(255),
  phone VARCHAR(20),
  resume_url VARCHAR(500),
  source VARCHAR(100),
  status VARCHAR(50) DEFAULT 'APPLIED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Performance
CREATE TABLE IF NOT EXISTS appraisal_cycles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  name VARCHAR(255) NOT NULL,
  start_date DATE,
  end_date DATE,
  status VARCHAR(50) DEFAULT 'DRAFT'
);
CREATE TABLE IF NOT EXISTS goals (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id UUID REFERENCES employees(id),
  cycle_id UUID REFERENCES appraisal_cycles(id),
  title VARCHAR(500),
  kpi_text TEXT,
  target_value DECIMAL(10,2),
  achievement_value DECIMAL(10,2),
  status VARCHAR(50),
  due_date DATE
);

-- Audit
CREATE TABLE IF NOT EXISTS audit_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(100),
  entity_id UUID,
  old_values JSONB,
  new_values JSONB,
  ip_address VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);

-- Users (authentication)
-- The default admin user is seeded by the auth-service on startup with a
-- runtime-generated BCrypt hash that matches the configured password encoder.
CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id UUID REFERENCES companies(id),
  employee_id UUID REFERENCES employees(id),
  username VARCHAR(100) UNIQUE NOT NULL,
  email VARCHAR(255) UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(255),
  role VARCHAR(50) NOT NULL DEFAULT 'EMPLOYEE',
  is_active BOOLEAN DEFAULT true,
  is_locked BOOLEAN DEFAULT false,
  failed_login_attempts INTEGER DEFAULT 0,
  last_login_at TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_company ON users(company_id);

-- Seed data
INSERT INTO companies (id, name, code) VALUES (gen_random_uuid(), 'U Hr Inc.', 'UHR001') ON CONFLICT DO NOTHING;

-- NOTE: The default admin user (username: "admin@uhr", password: "admin123")
-- is seeded by the auth-service on startup using a real BCrypt hash computed
-- at runtime. This guarantees the hash matches the configured password encoder.

CREATE TABLE IF NOT EXISTS revoked_tokens (
  id BIGSERIAL PRIMARY KEY,
  jti VARCHAR(100) NOT NULL UNIQUE,
  user_id UUID,
  revoked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at TIMESTAMP NOT NULL
);
CREATE INDEX idx_revoked_jti ON revoked_tokens(jti);

-- Seed sample departments
DO $$
DECLARE
  v_company_id UUID;
  v_eng_id UUID;
  v_hr_id UUID;
  v_sales_id UUID;
  v_finance_id UUID;
BEGIN
  SELECT id INTO v_company_id FROM companies WHERE code = 'UHR001' LIMIT 1;
  IF v_company_id IS NOT NULL THEN
    INSERT INTO departments (id, company_id, name, code) VALUES
      (gen_random_uuid(), v_company_id, 'Engineering', 'ENG'),
      (gen_random_uuid(), v_company_id, 'Human Resources', 'HR'),
      (gen_random_uuid(), v_company_id, 'Sales', 'SAL'),
      (gen_random_uuid(), v_company_id, 'Finance', 'FIN')
    ON CONFLICT DO NOTHING;

    SELECT id INTO v_eng_id FROM departments WHERE code = 'ENG' AND company_id = v_company_id LIMIT 1;
    SELECT id INTO v_hr_id FROM departments WHERE code = 'HR' AND company_id = v_company_id LIMIT 1;
    SELECT id INTO v_sales_id FROM departments WHERE code = 'SAL' AND company_id = v_company_id LIMIT 1;
    SELECT id INTO v_finance_id FROM departments WHERE code = 'FIN' AND company_id = v_company_id LIMIT 1;

    INSERT INTO positions (id, company_id, department_id, title, level) VALUES
      (gen_random_uuid(), v_company_id, v_eng_id, 'Software Engineer', 3),
      (gen_random_uuid(), v_company_id, v_eng_id, 'Engineering Manager', 5),
      (gen_random_uuid(), v_company_id, v_hr_id, 'HR Executive', 3),
      (gen_random_uuid(), v_company_id, v_sales_id, 'Sales Manager', 5),
      (gen_random_uuid(), v_company_id, v_finance_id, 'Accountant', 3)
    ON CONFLICT DO NOTHING;
  END IF;
END$$;

-- Seed sample employees
DO $$
DECLARE
  v_company_id UUID;
BEGIN
  SELECT id INTO v_company_id FROM companies WHERE code = 'UHR001' LIMIT 1;
  IF v_company_id IS NOT NULL THEN
    INSERT INTO employees (id, company_id, employee_id, first_name, last_name, email, employment_status, date_of_joining, is_active) VALUES
      (gen_random_uuid(), v_company_id, 'EMP-1001', 'John', 'Doe', 'john.doe@uhr.com', 'Active', '2023-01-15', true),
      (gen_random_uuid(), v_company_id, 'EMP-1002', 'Jane', 'Smith', 'jane.smith@uhr.com', 'Active', '2023-03-22', true),
      (gen_random_uuid(), v_company_id, 'EMP-1003', 'Mike', 'Johnson', 'mike.johnson@uhr.com', 'Active', '2022-11-10', true),
      (gen_random_uuid(), v_company_id, 'EMP-1004', 'Sarah', 'Williams', 'sarah.williams@uhr.com', 'Active', '2024-02-01', true),
      (gen_random_uuid(), v_company_id, 'EMP-1005', 'David', 'Brown', 'david.brown@uhr.com', 'Active', '2023-07-18', true),
      (gen_random_uuid(), v_company_id, 'EMP-1006', 'Lisa', 'Anderson', 'lisa.anderson@uhr.com', 'Active', '2024-05-12', true),
      (gen_random_uuid(), v_company_id, 'EMP-1007', 'Robert', 'Fox', 'robert.fox@uhr.com', 'Active', '2024-08-25', true),
      (gen_random_uuid(), v_company_id, 'EMP-1008', 'Emma', 'Wilson', 'emma.wilson@uhr.com', 'Active', '2024-09-30', true)
    ON CONFLICT (employee_id) DO NOTHING;
  END IF;
END$$;

-- =====================================================================
-- Phase 1.1 RBAC Foundation (additive, idempotent).
-- Mirror of database/migrations/V1_1__rbac_foundation.sql so that a fresh
-- docker-compose bring-up provisions the new tables on first init.
-- =====================================================================

CREATE TABLE IF NOT EXISTS feature_flags (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  flag_key      VARCHAR(120) UNIQUE NOT NULL,
  enabled       BOOLEAN NOT NULL DEFAULT false,
  description   TEXT,
  scope         VARCHAR(40) NOT NULL DEFAULT 'GLOBAL',
  scope_id      UUID,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by    UUID
);
CREATE INDEX IF NOT EXISTS idx_feature_flags_key   ON feature_flags(flag_key);
CREATE INDEX IF NOT EXISTS idx_feature_flags_scope ON feature_flags(scope, scope_id);

CREATE TABLE IF NOT EXISTS roles (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id    UUID REFERENCES companies(id),
  code          VARCHAR(80) NOT NULL,
  name          VARCHAR(150) NOT NULL,
  description   TEXT,
  is_system     BOOLEAN NOT NULL DEFAULT false,
  is_active     BOOLEAN NOT NULL DEFAULT true,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_roles_company_code UNIQUE (company_id, code)
);
CREATE INDEX IF NOT EXISTS idx_roles_company ON roles(company_id);
CREATE INDEX IF NOT EXISTS idx_roles_code    ON roles(code);

CREATE TABLE IF NOT EXISTS permissions (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code          VARCHAR(120) UNIQUE NOT NULL,
  resource      VARCHAR(80)  NOT NULL,
  action        VARCHAR(80)  NOT NULL,
  description   TEXT,
  is_system     BOOLEAN NOT NULL DEFAULT true,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_perm_resource ON permissions(resource);

CREATE TABLE IF NOT EXISTS role_permissions (
  role_id        UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  permission_id  UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
  granted_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  granted_by     UUID,
  PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS user_roles (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id        UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id        UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  company_id     UUID REFERENCES companies(id),
  effective_from DATE NOT NULL DEFAULT CURRENT_DATE,
  effective_to   DATE,
  assigned_by    UUID,
  assigned_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_active      BOOLEAN NOT NULL DEFAULT true,
  CONSTRAINT uk_user_role UNIQUE (user_id, role_id, company_id)
);
CREATE INDEX IF NOT EXISTS idx_user_roles_user   ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role   ON user_roles(role_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_active ON user_roles(is_active);

CREATE TABLE IF NOT EXISTS field_permissions (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  role_id       UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  entity_type   VARCHAR(80) NOT NULL,
  field_name    VARCHAR(120) NOT NULL,
  access_level  VARCHAR(20) NOT NULL,
  mask_pattern  VARCHAR(60),
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_field_perm UNIQUE (role_id, entity_type, field_name)
);
CREATE INDEX IF NOT EXISTS idx_field_perm_role   ON field_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_field_perm_entity ON field_permissions(entity_type);

CREATE TABLE IF NOT EXISTS access_scopes (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id       UUID REFERENCES users(id) ON DELETE CASCADE,
  role_id       UUID REFERENCES roles(id) ON DELETE CASCADE,
  scope_type    VARCHAR(30) NOT NULL,
  scope_id      UUID,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_access_scope_principal CHECK (user_id IS NOT NULL OR role_id IS NOT NULL)
);
CREATE INDEX IF NOT EXISTS idx_scope_user ON access_scopes(user_id);
CREATE INDEX IF NOT EXISTS idx_scope_role ON access_scopes(role_id);

CREATE TABLE IF NOT EXISTS login_attempts (
  id              BIGSERIAL PRIMARY KEY,
  user_id         UUID,
  username        VARCHAR(255),
  ip_address      VARCHAR(64),
  user_agent      VARCHAR(500),
  success         BOOLEAN NOT NULL,
  failure_reason  VARCHAR(255),
  attempted_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_login_attempts_user     ON login_attempts(user_id);
CREATE INDEX IF NOT EXISTS idx_login_attempts_username ON login_attempts(username);
CREATE INDEX IF NOT EXISTS idx_login_attempts_time     ON login_attempts(attempted_at DESC);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id       UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token_hash    VARCHAR(128) NOT NULL UNIQUE,
  expires_at    TIMESTAMP NOT NULL,
  used_at       TIMESTAMP,
  created_ip    VARCHAR(64),
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_pwd_reset_user    ON password_reset_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_pwd_reset_expires ON password_reset_tokens(expires_at);

INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.rbac.v2',            false, 'Multi-role + permission-aware RBAC (Phase 1.1). When OFF, legacy users.role single-role behaviour is used.', 'GLOBAL'),
  ('feature.audit.extended',     false, 'Extended audit logging on sensitive entities (Phase 1.2).', 'GLOBAL'),
  ('feature.field_permissions',  false, 'Service-layer field-level masking driven by field_permissions table.', 'GLOBAL'),
  ('feature.login_audit',        true,  'Persist login attempts to login_attempts table.', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
-- (The auth-service DataSeeder will populate roles/permissions/role_permissions/user_roles/field_permissions at startup.)

-- =====================================================================
-- Phase 1.3 Employee Master & Organization (V1_3, additive)
-- =====================================================================

-- employee_personal_details (1:1 with employees; PII)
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

-- employee_contact_details (1:1 with employees)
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
CREATE INDEX IF NOT EXISTS idx_emp_contact_email  ON employee_contact_details(personal_email);
CREATE INDEX IF NOT EXISTS idx_emp_contact_mobile ON employee_contact_details(mobile);

-- employee_job_details (1:1; current snapshot)
CREATE TABLE IF NOT EXISTS employee_job_details (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL UNIQUE REFERENCES employees(id) ON DELETE CASCADE,
  position_id         UUID REFERENCES positions(id),
  department_id       UUID REFERENCES departments(id),
  job_title_id        UUID,
  reporting_manager_id UUID REFERENCES employees(id),
  legal_entity_id     UUID,
  team_id             UUID,
  location_id         UUID,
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

-- employment_history (1:N; effective-dated audit)
CREATE TABLE IF NOT EXISTS employment_history (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  change_type         VARCHAR(40) NOT NULL,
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
CREATE INDEX IF NOT EXISTS idx_emp_hist_employee ON employment_history(employee_id, effective_from DESC);
CREATE INDEX IF NOT EXISTS idx_emp_hist_type     ON employment_history(change_type);

-- reporting_lines (1:N; manager chain)
CREATE TABLE IF NOT EXISTS reporting_lines (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id         UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  manager_id          UUID NOT NULL REFERENCES employees(id),
  line_type           VARCHAR(20) NOT NULL DEFAULT 'PRIMARY',
  effective_from      DATE NOT NULL DEFAULT CURRENT_DATE,
  effective_to        DATE,
  created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_line_type CHECK (line_type IN ('PRIMARY', 'DOTTED', 'FUNCTIONAL', 'PROJECT'))
);
CREATE INDEX IF NOT EXISTS idx_rep_line_emp ON reporting_lines(employee_id, effective_from DESC);
CREATE INDEX IF NOT EXISTS idx_rep_line_mgr ON reporting_lines(manager_id, effective_from DESC);
CREATE UNIQUE INDEX IF NOT EXISTS uk_rep_line_primary
  ON reporting_lines(employee_id)
  WHERE line_type = 'PRIMARY' AND effective_to IS NULL;

-- locations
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

-- legal_entities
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

-- teams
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

-- job_titles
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

-- Late-bind FK constraints on employee_job_details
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

-- =====================================================================
-- Phase 1.4 Leave & Attendance Basic Flow Completion
-- (mirror of database/migrations/V1_4__leave_attendance_v2.sql)
-- =====================================================================

CREATE TABLE IF NOT EXISTS holiday_calendars (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(150) NOT NULL,
  code              VARCHAR(50),
  description       TEXT,
  country           VARCHAR(100),
  region            VARCHAR(100),
  is_default        BOOLEAN NOT NULL DEFAULT false,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_hol_cal_company_code UNIQUE (company_id, code)
);
CREATE INDEX IF NOT EXISTS idx_hol_cal_company  ON holiday_calendars(company_id);
CREATE INDEX IF NOT EXISTS idx_hol_cal_country   ON holiday_calendars(country);

CREATE TABLE IF NOT EXISTS holidays (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  calendar_id       UUID NOT NULL REFERENCES holiday_calendars(id) ON DELETE CASCADE,
  name              VARCHAR(150) NOT NULL,
  holiday_date      DATE NOT NULL,
  holiday_type      VARCHAR(40) NOT NULL DEFAULT 'PUBLIC',
  is_optional       BOOLEAN NOT NULL DEFAULT false,
  description       TEXT,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_holiday_type CHECK (holiday_type IN ('PUBLIC','BANK','OPTIONAL','COMPANY','RESTRICTED'))
);
CREATE INDEX IF NOT EXISTS idx_holiday_calendar ON holidays(calendar_id);
CREATE INDEX IF NOT EXISTS idx_holiday_date     ON holidays(holiday_date);
CREATE UNIQUE INDEX IF NOT EXISTS uk_holiday_cal_date
  ON holidays(calendar_id, holiday_date);

CREATE TABLE IF NOT EXISTS attendance_regularizations (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id          UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  attendance_date      DATE NOT NULL,
  requested_check_in   TIMESTAMP,
  requested_check_out  TIMESTAMP,
  actual_check_in      TIMESTAMP,
  actual_check_out     TIMESTAMP,
  reason               TEXT NOT NULL,
  status               VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  requested_by         UUID NOT NULL,
  approver_id          UUID REFERENCES employees(id),
  approver_comment     TEXT,
  approved_at          TIMESTAMP,
  approval_request_id  UUID,
  created_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_reg_status CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED'))
);
CREATE INDEX IF NOT EXISTS idx_reg_employee   ON attendance_regularizations(employee_id);
CREATE INDEX IF NOT EXISTS idx_reg_status     ON attendance_regularizations(status);
CREATE INDEX IF NOT EXISTS idx_reg_date       ON attendance_regularizations(attendance_date);

CREATE TABLE IF NOT EXISTS leave_policies (
  id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id               UUID REFERENCES companies(id) ON DELETE CASCADE,
  leave_type_id            UUID NOT NULL REFERENCES leave_types(id) ON DELETE CASCADE,
  name                     VARCHAR(150) NOT NULL,
  description              TEXT,
  annual_entitlement       DECIMAL(5,2) NOT NULL DEFAULT 0,
  accrual_method           VARCHAR(40)  NOT NULL DEFAULT 'YEARLY',
  accrual_frequency        VARCHAR(40),
  accrual_amount           DECIMAL(5,2),
  prorate_on_joining       BOOLEAN NOT NULL DEFAULT true,
  carry_forward_allowed    BOOLEAN NOT NULL DEFAULT false,
  max_carry_forward_days   DECIMAL(5,2),
  carry_forward_expiry_months INTEGER,
  encashment_allowed       BOOLEAN NOT NULL DEFAULT false,
  max_encashment_days      DECIMAL(5,2),
  min_days_per_request     DECIMAL(5,2),
  max_days_per_request     DECIMAL(5,2),
  max_consecutive_days     DECIMAL(5,2),
  advance_notice_days      INTEGER,
  requires_document        BOOLEAN NOT NULL DEFAULT false,
  document_required_after_days DECIMAL(5,2),
  applicable_gender        VARCHAR(20),
  applicable_employment_types VARCHAR(255),
  applicable_after_probation BOOLEAN NOT NULL DEFAULT false,
  is_active                BOOLEAN NOT NULL DEFAULT true,
  effective_from           DATE,
  effective_to             DATE,
  created_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_lpolicy_company  ON leave_policies(company_id);
CREATE INDEX IF NOT EXISTS idx_lpolicy_type     ON leave_policies(leave_type_id);

CREATE TABLE IF NOT EXISTS leave_policy_assignments (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  policy_id         UUID NOT NULL REFERENCES leave_policies(id) ON DELETE CASCADE,
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  department_id     UUID REFERENCES departments(id) ON DELETE CASCADE,
  employee_id       UUID REFERENCES employees(id) ON DELETE CASCADE,
  effective_from    DATE NOT NULL DEFAULT CURRENT_DATE,
  effective_to      DATE,
  priority          INTEGER NOT NULL DEFAULT 100,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_assignment_target CHECK (
    company_id IS NOT NULL OR department_id IS NOT NULL OR employee_id IS NOT NULL
  )
);
CREATE INDEX IF NOT EXISTS idx_lpa_policy       ON leave_policy_assignments(policy_id);
CREATE INDEX IF NOT EXISTS idx_lpa_company      ON leave_policy_assignments(company_id);
CREATE INDEX IF NOT EXISTS idx_lpa_department   ON leave_policy_assignments(department_id);
CREATE INDEX IF NOT EXISTS idx_lpa_employee     ON leave_policy_assignments(employee_id);

CREATE TABLE IF NOT EXISTS leave_accrual_ledger (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id       UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  leave_type_id     UUID NOT NULL REFERENCES leave_types(id) ON DELETE CASCADE,
  policy_id         UUID REFERENCES leave_policies(id) ON DELETE SET NULL,
  period_year       INTEGER NOT NULL,
  period_month      INTEGER,
  accrual_type      VARCHAR(30) NOT NULL,
  days              DECIMAL(5,2) NOT NULL,
  balance_after     DECIMAL(5,2),
  reference         VARCHAR(255),
  notes             TEXT,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_accrual_type CHECK (accrual_type IN ('INITIAL','MONTHLY','QUARTERLY','YEARLY','CARRY_FORWARD','ENCASHMENT','ADJUSTMENT','CANCEL'))
);
CREATE INDEX IF NOT EXISTS idx_accrual_emp_type  ON leave_accrual_ledger(employee_id, leave_type_id, period_year);
CREATE INDEX IF NOT EXISTS idx_accrual_period    ON leave_accrual_ledger(period_year, period_month);
CREATE INDEX IF NOT EXISTS idx_accrual_type      ON leave_accrual_ledger(accrual_type);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'attendance_records' AND column_name = 'regularization_id') THEN
    ALTER TABLE attendance_records ADD COLUMN regularization_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'attendance_records' AND column_name = 'is_regularized') THEN
    ALTER TABLE attendance_records ADD COLUMN is_regularized BOOLEAN NOT NULL DEFAULT false;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_applications' AND column_name = 'policy_id') THEN
    ALTER TABLE leave_applications ADD COLUMN policy_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_applications' AND column_name = 'approval_request_id') THEN
    ALTER TABLE leave_applications ADD COLUMN approval_request_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_applications' AND column_name = 'workflow_status') THEN
    ALTER TABLE leave_applications ADD COLUMN workflow_status VARCHAR(30) DEFAULT 'NOT_SUBMITTED';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_applications' AND column_name = 'working_days') THEN
    ALTER TABLE leave_applications ADD COLUMN working_days DECIMAL(5,2);
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_applications' AND column_name = 'holiday_days') THEN
    ALTER TABLE leave_applications ADD COLUMN holiday_days DECIMAL(5,2) DEFAULT 0;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_balances' AND column_name = 'policy_id') THEN
    ALTER TABLE leave_balances ADD COLUMN policy_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_balances' AND column_name = 'last_accrual_date') THEN
    ALTER TABLE leave_balances ADD COLUMN last_accrual_date DATE;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'leave_balances' AND column_name = 'carry_forward_expiry') THEN
    ALTER TABLE leave_balances ADD COLUMN carry_forward_expiry DATE;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'shifts' AND column_name = 'weekend_days') THEN
    ALTER TABLE shifts ADD COLUMN weekend_days VARCHAR(20) DEFAULT 'SAT,SUN';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'shifts' AND column_name = 'late_grace_minutes') THEN
    ALTER TABLE shifts ADD COLUMN late_grace_minutes INTEGER DEFAULT 15;
  END IF;
END$$;

INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.leave.policies',     false, 'Use configurable leave_policies for accrual/carry-forward (Phase 1.4).', 'GLOBAL'),
  ('feature.leave.accrual',       false, 'Run scheduled accrual job (Phase 1.4).', 'GLOBAL'),
  ('feature.leave.holidays',      true,  'Apply holiday calendar when computing working days.', 'GLOBAL'),
  ('feature.attendance.regularization', true, 'Attendance regularization flow (Phase 1.4).', 'GLOBAL'),
  ('feature.attendance.late_calc', true,  'Compute isLate/workingHours from shift on check-in/check-out.', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================================
-- Phase 1.5 Approval Workflow Foundation Extensions
-- (mirror of database/migrations/V1_5__approval_workflow_v2.sql)
-- =====================================================================

CREATE TABLE IF NOT EXISTS workflow_history (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  approval_request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
  step_id           UUID REFERENCES approval_steps(id) ON DELETE SET NULL,
  event_type        VARCHAR(40) NOT NULL,
  actor_id          UUID,
  actor_name        VARCHAR(150),
  actor_role        VARCHAR(80),
  from_status       VARCHAR(30),
  to_status         VARCHAR(30),
  comment           TEXT,
  metadata          JSONB,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_workflow_event_type CHECK (event_type IN (
    'CREATED','SUBMITTED','STEP_PENDING','STEP_APPROVED','STEP_REJECTED',
    'STEP_CANCELLED','DELEGATED','ESCALATED','COMMENT_ADDED','COMPLETED'
  ))
);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_req  ON workflow_history(approval_request_id);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_step ON workflow_history(step_id);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_type ON workflow_history(event_type);
CREATE INDEX IF NOT EXISTS idx_workflow_hist_time ON workflow_history(created_at DESC);

CREATE TABLE IF NOT EXISTS approval_delegations (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  delegator_id      UUID NOT NULL,
  delegate_id       UUID NOT NULL,
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  workflow_key      VARCHAR(80),
  effective_from    DATE NOT NULL,
  effective_to      DATE NOT NULL,
  reason            TEXT,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_delegation_range CHECK (effective_to >= effective_from)
);
CREATE INDEX IF NOT EXISTS idx_delegation_delegator ON approval_delegations(delegator_id);
CREATE INDEX IF NOT EXISTS idx_delegation_delegate  ON approval_delegations(delegate_id);
CREATE INDEX IF NOT EXISTS idx_delegation_active    ON approval_delegations(is_active, effective_from, effective_to);
CREATE INDEX IF NOT EXISTS idx_delegation_workflow  ON approval_delegations(workflow_key);

CREATE TABLE IF NOT EXISTS workflow_escalations (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  approval_request_id UUID NOT NULL REFERENCES approval_requests(id) ON DELETE CASCADE,
  step_id           UUID REFERENCES approval_steps(id) ON DELETE SET NULL,
  escalated_to_role VARCHAR(80) NOT NULL,
  escalated_to_user UUID,
  reason            VARCHAR(255) NOT NULL,
  escalated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  resolved_at       TIMESTAMP,
  resolution        VARCHAR(40)
);
CREATE INDEX IF NOT EXISTS idx_workflow_esc_req   ON workflow_escalations(approval_request_id);
CREATE INDEX IF NOT EXISTS idx_workflow_esc_time  ON workflow_escalations(escalated_at DESC);
CREATE INDEX IF NOT EXISTS idx_workflow_esc_open  ON workflow_escalations(resolved_at) WHERE resolved_at IS NULL;

CREATE TABLE IF NOT EXISTS workflow_step_actions (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  step_id           UUID NOT NULL REFERENCES approval_steps(id) ON DELETE CASCADE,
  actor_id          UUID,
  actor_name        VARCHAR(150),
  action            VARCHAR(40) NOT NULL,
  comment           TEXT,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_step_actions_step ON workflow_step_actions(step_id);
CREATE INDEX IF NOT EXISTS idx_step_actions_time ON workflow_step_actions(created_at DESC);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_steps' AND column_name = 'assigned_to_user_id') THEN
    ALTER TABLE approval_steps ADD COLUMN assigned_to_user_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_steps' AND column_name = 'delegated_from_user_id') THEN
    ALTER TABLE approval_steps ADD COLUMN delegated_from_user_id UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_steps' AND column_name = 'escalation_level') THEN
    ALTER TABLE approval_steps ADD COLUMN escalation_level INTEGER NOT NULL DEFAULT 0;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'final_decision_by') THEN
    ALTER TABLE approval_requests ADD COLUMN final_decision_by UUID;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'final_decision_at') THEN
    ALTER TABLE approval_requests ADD COLUMN final_decision_at TIMESTAMP;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'cancelled_at') THEN
    ALTER TABLE approval_requests ADD COLUMN cancelled_at TIMESTAMP;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'approval_requests' AND column_name = 'cancellation_reason') THEN
    ALTER TABLE approval_requests ADD COLUMN cancellation_reason TEXT;
  END IF;
END$$;

INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.approval.history',    true,  'Persist workflow_history and step actions (Phase 1.5).', 'GLOBAL'),
  ('feature.approval.delegation', true,  'Allow approvers to delegate to another user (Phase 1.5).', 'GLOBAL'),
  ('feature.approval.escalation', false, 'Run scheduled SLA escalation job (Phase 1.5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================================
-- Phase 1.6 Notifications, Reports, ESS/MSS, Feature Flags
-- (mirror of database/migrations/V1_6__notifications_reports_ess_mss.sql)
-- =====================================================================

CREATE TABLE IF NOT EXISTS in_app_notifications (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  recipient_id      UUID NOT NULL,
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  category          VARCHAR(40) NOT NULL DEFAULT 'INFO',
  priority          VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
  title             VARCHAR(255) NOT NULL,
  body              TEXT,
  icon              VARCHAR(80),
  link              VARCHAR(500),
  source_service    VARCHAR(80),
  source_entity     VARCHAR(80),
  source_id         UUID,
  is_read           BOOLEAN NOT NULL DEFAULT false,
  read_at           TIMESTAMP,
  delivered_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_inapp_category CHECK (category IN ('INFO','SUCCESS','WARNING','ERROR','ACTION_REQUIRED')),
  CONSTRAINT chk_inapp_priority CHECK (priority IN ('LOW','NORMAL','HIGH','URGENT'))
);
CREATE INDEX IF NOT EXISTS idx_inapp_recipient  ON in_app_notifications(recipient_id, delivered_at DESC);
CREATE INDEX IF NOT EXISTS idx_inapp_unread     ON in_app_notifications(recipient_id, is_read) WHERE is_read = false;
CREATE INDEX IF NOT EXISTS idx_inapp_source     ON in_app_notifications(source_service, source_entity, source_id);
CREATE INDEX IF NOT EXISTS idx_inapp_priority   ON in_app_notifications(recipient_id, priority) WHERE is_read = false;

CREATE TABLE IF NOT EXISTS notification_preferences (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id           UUID NOT NULL,
  event_key         VARCHAR(80) NOT NULL,
  channel_email     BOOLEAN NOT NULL DEFAULT true,
  channel_sms       BOOLEAN NOT NULL DEFAULT false,
  channel_in_app    BOOLEAN NOT NULL DEFAULT true,
  channel_push      BOOLEAN NOT NULL DEFAULT false,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_notif_pref UNIQUE (user_id, event_key)
);
CREATE INDEX IF NOT EXISTS idx_notif_pref_user ON notification_preferences(user_id);

CREATE TABLE IF NOT EXISTS report_definitions (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code              VARCHAR(80) UNIQUE NOT NULL,
  name              VARCHAR(150) NOT NULL,
  description       TEXT,
  module            VARCHAR(40) NOT NULL,
  query_template    TEXT,
  columns           JSONB,
  default_filters   JSONB,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_report_def_module ON report_definitions(module);

CREATE TABLE IF NOT EXISTS saved_reports (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id           UUID NOT NULL,
  report_code       VARCHAR(80) NOT NULL,
  name              VARCHAR(150) NOT NULL,
  filters           JSONB,
  schedule          VARCHAR(40),
  last_run_at       TIMESTAMP,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_saved_reports_def FOREIGN KEY (report_code) REFERENCES report_definitions(code) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_saved_reports_user ON saved_reports(user_id);

INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.notifications.in_app', true,  'Persist in-app notifications (Phase 1.6).', 'GLOBAL'),
  ('feature.reports.basic',         true,  'Basic reporting endpoints in analytics-service (Phase 1.6).', 'GLOBAL'),
  ('feature.ess',                   true,  'Employee self-service pages wired to APIs (Phase 1.6).', 'GLOBAL'),
  ('feature.mss',                   true,  'Manager self-service pages wired to APIs (Phase 1.6).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================
-- V2_0__custom_fields.sql (Phase 2.0)
-- =====================================================
CREATE TABLE IF NOT EXISTS entity_custom_field_defs (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  entity_type       VARCHAR(60) NOT NULL,
  field_key         VARCHAR(80) NOT NULL,
  label             VARCHAR(120) NOT NULL,
  description       TEXT,
  data_type         VARCHAR(20) NOT NULL,
  select_options    JSONB,
  is_required       BOOLEAN NOT NULL DEFAULT false,
  is_searchable     BOOLEAN NOT NULL DEFAULT false,
  display_order     INTEGER NOT NULL DEFAULT 0,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_ecfd UNIQUE (company_id, entity_type, field_key),
  CONSTRAINT chk_ecfd_type CHECK (data_type IN ('TEXT','NUMBER','BOOLEAN','DATE','SELECT'))
);
CREATE INDEX IF NOT EXISTS idx_ecfd_lookup ON entity_custom_field_defs(entity_type, is_active);

CREATE TABLE IF NOT EXISTS entity_custom_field_values (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  field_id          UUID NOT NULL REFERENCES entity_custom_field_defs(id) ON DELETE CASCADE,
  entity_id         UUID NOT NULL,
  value_text        TEXT,
  value_number      NUMERIC(20,4),
  value_boolean     BOOLEAN,
  value_date        DATE,
  value_select      VARCHAR(200),
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_ecfv UNIQUE (field_id, entity_id)
);
CREATE INDEX IF NOT EXISTS idx_ecfv_entity ON entity_custom_field_values(entity_id);
CREATE INDEX IF NOT EXISTS idx_ecfv_text   ON entity_custom_field_values(field_id, value_text);
CREATE INDEX IF NOT EXISTS idx_ecfv_num    ON entity_custom_field_values(field_id, value_number);

-- =====================================================
-- V2_1__attendance_rules.sql (Phase 2.2)
-- =====================================================
CREATE TABLE IF NOT EXISTS shift_assignments (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id       UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  shift_id          UUID NOT NULL REFERENCES shifts(id) ON DELETE RESTRICT,
  effective_from    DATE NOT NULL,
  effective_to      DATE,
  reason            TEXT,
  created_by        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_shift_assign UNIQUE (employee_id, effective_from)
);
CREATE INDEX IF NOT EXISTS idx_shift_assign_emp ON shift_assignments(employee_id, effective_to);

CREATE TABLE IF NOT EXISTS overtime_rules (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  rule_type         VARCHAR(30) NOT NULL,
  flat_rate_per_hr  NUMERIC(10,2),
  multiplier        NUMERIC(4,2),
  daily_cap_minutes INTEGER       DEFAULT 240,
  weekly_cap_minutes INTEGER      DEFAULT 1200,
  requires_approval BOOLEAN       DEFAULT true,
  is_active         BOOLEAN       DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_overtime_type CHECK (rule_type IN ('FLAT_RATE','MULTIPLIER','COMBO'))
);

CREATE TABLE IF NOT EXISTS geo_fence_zones (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  latitude          NUMERIC(10,6) NOT NULL,
  longitude         NUMERIC(10,6) NOT NULL,
  radius_meters     INTEGER NOT NULL DEFAULT 150,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_geo_fence_company ON geo_fence_zones(company_id, is_active);

CREATE TABLE IF NOT EXISTS late_policies (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  grace_minutes     INTEGER NOT NULL DEFAULT 15,
  penalty_per_occurrence NUMERIC(10,2) DEFAULT 0,
  max_occurrences_per_month INTEGER DEFAULT 3,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.attendance.shifts',   true, 'Per-employee shift assignment + late-grace rule (Phase 2.2).', 'GLOBAL'),
  ('feature.attendance.overtime', true, 'Overtime rule configuration and daily/weekly caps (Phase 2.2).', 'GLOBAL'),
  ('feature.attendance.geo_fence',true, 'Geo-fence zone stub for site check-in (Phase 2.2).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================
-- V2_2__documents.sql (Phase 2.3)
-- =====================================================
CREATE TABLE IF NOT EXISTS documents (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(200) NOT NULL,
  description       TEXT,
  category          VARCHAR(60),
  owner_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
  storage_provider  VARCHAR(20) NOT NULL DEFAULT 'LOCAL',
  storage_path      TEXT,
  current_version   INTEGER NOT NULL DEFAULT 1,
  content_type      VARCHAR(80),
  size_bytes        BIGINT,
  is_confidential   BOOLEAN NOT NULL DEFAULT false,
  status            VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  retention_until   DATE,
  expiry_date       DATE,
  tags              TEXT[],
  created_by        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_doc_status CHECK (status IN ('ACTIVE','ARCHIVED','DELETED'))
);
CREATE INDEX IF NOT EXISTS idx_doc_company  ON documents(company_id, status);
CREATE INDEX IF NOT EXISTS idx_doc_owner    ON documents(owner_employee_id);
CREATE INDEX IF NOT EXISTS idx_doc_category ON documents(category);
CREATE INDEX IF NOT EXISTS idx_doc_expiry   ON documents(expiry_date) WHERE status = 'ACTIVE';

CREATE TABLE IF NOT EXISTS document_versions (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id       UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  version_number    INTEGER NOT NULL,
  storage_path      TEXT NOT NULL,
  file_name         VARCHAR(255) NOT NULL,
  content_type      VARCHAR(80),
  size_bytes        BIGINT,
  change_note       TEXT,
  uploaded_by       UUID,
  uploaded_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_doc_version UNIQUE (document_id, version_number)
);
CREATE INDEX IF NOT EXISTS idx_doc_version_doc ON document_versions(document_id, version_number DESC);

CREATE TABLE IF NOT EXISTS document_access (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id          UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  accessor_employee_id UUID REFERENCES employees(id) ON DELETE CASCADE,
  accessor_role        VARCHAR(60),
  access_type          VARCHAR(20) NOT NULL,
  granted_by           UUID,
  granted_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at           TIMESTAMP,
  CONSTRAINT chk_access_type CHECK (access_type IN ('READ','WRITE','DELETE'))
);
CREATE INDEX IF NOT EXISTS idx_doc_access_doc ON document_access(document_id);
CREATE INDEX IF NOT EXISTS idx_doc_access_emp ON document_access(accessor_employee_id);

CREATE TABLE IF NOT EXISTS retention_policies (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  category          VARCHAR(60),
  retention_years   INTEGER NOT NULL DEFAULT 7,
  archive_after_years INTEGER DEFAULT 3,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS document_audit_logs (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id       UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  action            VARCHAR(40) NOT NULL,
  actor_employee_id UUID,
  details           JSONB,
  occurred_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_doc_audit_doc   ON document_audit_logs(document_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_doc_audit_actor ON document_audit_logs(actor_employee_id, occurred_at DESC);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.documents.v2',            true, 'Document module: master + versioning + access (Phase 2.3).', 'GLOBAL'),
  ('feature.documents.access',        true, 'Per-document access grants (Phase 2.3).', 'GLOBAL'),
  ('feature.documents.expiry_alerts', true, 'Expiring document alerts via in-app notification (Phase 2.3).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================
-- V2_3__workflow_step_templates.sql (Phase 2.4)
-- =====================================================
CREATE TABLE IF NOT EXISTS workflow_step_templates (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  workflow_key      VARCHAR(80) NOT NULL,
  step_number       INTEGER NOT NULL,
  approver_role     VARCHAR(60) NOT NULL,
  approver_employee_id UUID,
  description       TEXT,
  is_required       BOOLEAN NOT NULL DEFAULT true,
  sla_hours         INTEGER,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_wst UNIQUE (workflow_key, step_number)
);
CREATE INDEX IF NOT EXISTS idx_wst_workflow ON workflow_step_templates(workflow_key);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.approval.workflow_templates', true, 'HR-configurable workflow step templates (Phase 2.4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================
-- V2_4__profile_update_requests.sql (Phase 2.6)
-- =====================================================
CREATE TABLE IF NOT EXISTS profile_update_requests (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  employee_id       UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
  field_name        VARCHAR(60) NOT NULL,
  field_path        VARCHAR(60) NOT NULL,
  old_value         TEXT,
  new_value         TEXT NOT NULL,
  reason            TEXT,
  status            VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  approver_id       UUID,
  approver_comments TEXT,
  approved_at       TIMESTAMP,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_pur_status CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED'))
);
CREATE INDEX IF NOT EXISTS idx_pur_employee ON profile_update_requests(employee_id, status);
CREATE INDEX IF NOT EXISTS idx_pur_approver ON profile_update_requests(approver_id, status);
CREATE INDEX IF NOT EXISTS idx_pur_pending  ON profile_update_requests(status) WHERE status = 'PENDING';

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.ess.profile_update', true, 'ESS employee profile-update requests with manager approval (Phase 2.6).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================
-- V2_5__compliance.sql (Phase 2.7)
-- =====================================================
CREATE TABLE IF NOT EXISTS data_export_requests (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  requested_by      UUID NOT NULL,
  subject_employee_id UUID NOT NULL,
  export_type       VARCHAR(40) NOT NULL,
  status            VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  approver_id       UUID,
  approver_comments TEXT,
  storage_path      TEXT,
  requested_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  decided_at        TIMESTAMP,
  completed_at      TIMESTAMP,
  expires_at        TIMESTAMP,
  CONSTRAINT chk_der_status CHECK (status IN ('PENDING','APPROVED','REJECTED','COMPLETED','FAILED'))
);
CREATE INDEX IF NOT EXISTS idx_der_subject  ON data_export_requests(subject_employee_id);
CREATE INDEX IF NOT EXISTS idx_der_approver ON data_export_requests(approver_id, status);
CREATE INDEX IF NOT EXISTS idx_der_pending  ON data_export_requests(status) WHERE status = 'PENDING';

CREATE TABLE IF NOT EXISTS data_subject_requests (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  subject_employee_id UUID NOT NULL,
  request_type      VARCHAR(40) NOT NULL,
  description       TEXT,
  status            VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  fulfilled_at      TIMESTAMP,
  fulfilled_by      UUID,
  notes             TEXT,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_dsr_type CHECK (request_type IN ('ACCESS','RECTIFICATION','ERASURE','RESTRICTION','PORTABILITY')),
  CONSTRAINT chk_dsr_status CHECK (status IN ('OPEN','IN_PROGRESS','FULFILLED','REJECTED'))
);
CREATE INDEX IF NOT EXISTS idx_dsr_subject ON data_subject_requests(subject_employee_id, status);
CREATE INDEX IF NOT EXISTS idx_dsr_status  ON data_subject_requests(status);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.compliance.export',    true, 'Data export requests with HR approval (Phase 2.7).', 'GLOBAL'),
  ('feature.compliance.dsr',       true, 'GDPR-style data subject requests (Phase 2.7).', 'GLOBAL'),
  ('feature.compliance.retention', true, 'Retention policy enforcement (Phase 2.7).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================
-- V2_6__recruitment_enhancements.sql (Phase 3.1)
-- =====================================================
CREATE TABLE IF NOT EXISTS job_postings (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  requisition_id    UUID NOT NULL,
  title             VARCHAR(200) NOT NULL,
  description       TEXT,
  location          VARCHAR(120),
  employment_type   VARCHAR(30) DEFAULT 'FULL_TIME',
  salary_min        NUMERIC(12,2),
  salary_max        NUMERIC(12,2),
  currency          VARCHAR(3) DEFAULT 'INR',
  is_remote         BOOLEAN DEFAULT false,
  application_deadline DATE,
  status            VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  published_at      TIMESTAMP,
  closed_at         TIMESTAMP,
  company_id        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_jp_status CHECK (status IN ('DRAFT','PUBLISHED','CLOSED','ARCHIVED'))
);
CREATE INDEX IF NOT EXISTS idx_jp_status  ON job_postings(status);
CREATE INDEX IF NOT EXISTS idx_jp_company ON job_postings(company_id);

CREATE TABLE IF NOT EXISTS candidate_pipelines (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  candidate_id      UUID NOT NULL,
  requisition_id    UUID NOT NULL,
  stage             VARCHAR(40) NOT NULL,
  stage_order       INTEGER NOT NULL DEFAULT 0,
  entered_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  exited_at         TIMESTAMP,
  duration_hours    NUMERIC(8,2),
  decision          VARCHAR(30),
  decided_by        UUID,
  feedback          TEXT,
  metadata          JSONB,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_cp UNIQUE (candidate_id, requisition_id, stage)
);
CREATE INDEX IF NOT EXISTS idx_cp_candidate ON candidate_pipelines(candidate_id, entered_at DESC);
CREATE INDEX IF NOT EXISTS idx_cp_req       ON candidate_pipelines(requisition_id, stage);

CREATE TABLE IF NOT EXISTS offer_letters (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  candidate_id      UUID NOT NULL,
  requisition_id    UUID NOT NULL,
  offered_position  VARCHAR(200) NOT NULL,
  offered_salary    NUMERIC(12,2),
  currency          VARCHAR(3) DEFAULT 'INR',
  joining_date      DATE,
  valid_until       DATE,
  status            VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  sent_at           TIMESTAMP,
  responded_at      TIMESTAMP,
  signed_path       TEXT,
  notes             TEXT,
  company_id        UUID,
  created_by        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_ol_status CHECK (status IN ('DRAFT','SENT','ACCEPTED','REJECTED','EXPIRED','WITHDRAWN'))
);
CREATE INDEX IF NOT EXISTS idx_ol_candidate ON offer_letters(candidate_id);
CREATE INDEX IF NOT EXISTS idx_ol_status    ON offer_letters(status);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.recruitment.pipeline',  true, 'Candidate pipeline tracking + stage progression (Phase 3.1).', 'GLOBAL'),
  ('feature.recruitment.postings',  true, 'Job postings management (Phase 3.1).', 'GLOBAL'),
  ('feature.recruitment.offers',    true, 'Offer letter generation + tracking (Phase 3.1).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_7 — Onboarding Enhancements
-- ============================================================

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

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.onboarding',              true, 'Full onboarding module (Phase 3.2).', 'GLOBAL'),
  ('feature.onboarding.task_templates', true, 'Configurable onboarding task templates (Phase 3.2).', 'GLOBAL'),
  ('feature.onboarding.checklist',    true, 'Employee-facing onboarding checklist (Phase 3.2).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_8 — Separation & Offboarding Enhancements
-- ============================================================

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

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.separation',              true, 'Full separation/offboarding module (Phase 3.3).', 'GLOBAL'),
  ('feature.separation.fnf',          true, 'Final settlement calculation (Phase 3.3).', 'GLOBAL'),
  ('feature.separation.clearance',    true, 'Department-wise clearance checklist (Phase 3.3).', 'GLOBAL'),
  ('feature.separation.exit_interview', true, 'Exit interview recording (Phase 3.3).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_9 — Performance Enhancements
-- ============================================================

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

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.performance',            true, 'Full performance management module (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.goals',      true, 'Goal/OKR tracking (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.appraisals', true, 'Appraisal cycles + reviews (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.feedback',   true, '360° feedback (Phase 3.4).', 'GLOBAL'),
  ('feature.performance.competency', true, 'Competency assessment (Phase 3.4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_10 — Training Enhancements
-- ============================================================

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

CREATE TABLE IF NOT EXISTS course_skill_tags (
    course_id UUID REFERENCES courses(id) ON DELETE CASCADE,
    skill_tag VARCHAR(100)
);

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

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.training',             true, 'Full training & development module (Phase 3.5).', 'GLOBAL'),
  ('feature.training.programs',    true, 'Training program management (Phase 3.5).', 'GLOBAL'),
  ('feature.training.courses',     true, 'LMS course library (Phase 3.5).', 'GLOBAL'),
  ('feature.training.nominations', true, 'Training nominations + completion tracking (Phase 3.5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_11 — Integrations (Phase 3.7)
-- ============================================================

CREATE TABLE IF NOT EXISTS webhook_subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    url VARCHAR(500) NOT NULL,
    event_types TEXT NOT NULL,
    secret VARCHAR(200),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_wh_company ON webhook_subscriptions(company_id);

CREATE TABLE IF NOT EXISTS webhook_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id UUID NOT NULL REFERENCES webhook_subscriptions(id) ON DELETE CASCADE,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    attempts INT DEFAULT 0,
    last_attempt_at TIMESTAMP,
    last_error TEXT,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_we_subscription ON webhook_events(subscription_id);
CREATE INDEX IF NOT EXISTS idx_we_status ON webhook_events(status);

CREATE TABLE IF NOT EXISTS api_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    key_hash VARCHAR(200) NOT NULL,
    key_prefix VARCHAR(20) NOT NULL,
    scopes TEXT DEFAULT '*',
    is_active BOOLEAN DEFAULT true,
    expires_at TIMESTAMP,
    last_used_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_ak_company ON api_keys(company_id);
CREATE INDEX IF NOT EXISTS idx_ak_prefix ON api_keys(key_prefix);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.integrations',          true, 'Integration features (Phase 3.7).', 'GLOBAL'),
  ('feature.integrations.webhooks', true, 'Webhook event notifications (Phase 3.7).', 'GLOBAL'),
  ('feature.integrations.api_keys', true, 'API key management (Phase 3.7).', 'GLOBAL'),
  ('feature.integrations.erp',      true, 'ERP export stub (Phase 3.7).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_12 — SSO / MFA (Phase 3.8)
-- ============================================================

CREATE TABLE IF NOT EXISTS sso_providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    name VARCHAR(80) NOT NULL,
    protocol VARCHAR(20) NOT NULL,
    client_id VARCHAR(300),
    client_secret VARCHAR(500),
    metadata_url VARCHAR(500),
    authorization_url VARCHAR(500),
    token_url VARCHAR(500),
    userinfo_url VARCHAR(500),
    issuer VARCHAR(300),
    redirect_uri VARCHAR(500),
    certificate TEXT,
    domain_hint VARCHAR(200),
    is_active BOOLEAN DEFAULT true,
    allow_idp_initiated BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sso_company ON sso_providers(company_id);
CREATE INDEX IF NOT EXISTS idx_sso_domain ON sso_providers(domain_hint);

CREATE TABLE IF NOT EXISTS user_mfa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    mfa_type VARCHAR(30) NOT NULL DEFAULT 'TOTP',
    totp_secret VARCHAR(200),
    totp_issuer VARCHAR(100) DEFAULT 'U Hr',
    totp_account VARCHAR(200),
    is_enabled BOOLEAN DEFAULT false,
    is_verified BOOLEAN DEFAULT false,
    backup_codes TEXT,
    last_used_at TIMESTAMP,
    failed_attempts INT DEFAULT 0,
    locked_until TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_mfa_user ON user_mfa(user_id);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.sso',           true, 'SSO provider configuration (Phase 3.8).', 'GLOBAL'),
  ('feature.sso.saml',      true, 'SAML 2.0 SSO support (Phase 3.8).', 'GLOBAL'),
  ('feature.sso.oidc',      true, 'OpenID Connect SSO support (Phase 3.8).', 'GLOBAL'),
  ('feature.mfa',           true, 'Multi-factor authentication (Phase 3.8).', 'GLOBAL'),
  ('feature.mfa.totp',      true, 'TOTP-based 2FA (Phase 3.8).', 'GLOBAL'),
  ('feature.mfa.backup',    true, 'MFA backup codes (Phase 3.8).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================
-- V2_13 — Advanced Reporting (Phase 3.10)
-- ============================================================

CREATE TABLE IF NOT EXISTS report_templates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    created_by UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    data_source VARCHAR(60) NOT NULL,
    filters JSONB,
    columns JSONB,
    sort_by VARCHAR(100),
    sort_order VARCHAR(10) DEFAULT 'ASC',
    is_active BOOLEAN DEFAULT true,
    is_public BOOLEAN DEFAULT false,
    last_run_at TIMESTAMP,
    run_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_rt_company ON report_templates(company_id);
CREATE INDEX IF NOT EXISTS idx_rt_creator ON report_templates(created_by);

CREATE TABLE IF NOT EXISTS scheduled_reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID NOT NULL REFERENCES report_templates(id) ON DELETE CASCADE,
    company_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    schedule_cron VARCHAR(100) NOT NULL,
    schedule_timezone VARCHAR(80) DEFAULT 'UTC',
    recipients TEXT,
    format VARCHAR(20) DEFAULT 'CSV',
    is_active BOOLEAN DEFAULT true,
    last_run_at TIMESTAMP,
    next_run_at TIMESTAMP,
    last_status VARCHAR(30),
    last_error TEXT,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sr_template ON scheduled_reports(template_id);
CREATE INDEX IF NOT EXISTS idx_sr_company ON scheduled_reports(company_id);
CREATE INDEX IF NOT EXISTS idx_sr_active ON scheduled_reports(is_active, next_run_at);

CREATE TABLE IF NOT EXISTS report_runs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    template_id UUID REFERENCES report_templates(id) ON DELETE SET NULL,
    scheduled_id UUID REFERENCES scheduled_reports(id) ON DELETE SET NULL,
    company_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RUNNING',
    format VARCHAR(20) DEFAULT 'CSV',
    row_count INT DEFAULT 0,
    file_path VARCHAR(500),
    file_size_bytes BIGINT,
    error_message TEXT,
    started_at TIMESTAMP DEFAULT now(),
    completed_at TIMESTAMP,
    triggered_by UUID
);
CREATE INDEX IF NOT EXISTS idx_rr_template ON report_runs(template_id);
CREATE INDEX IF NOT EXISTS idx_rr_company ON report_runs(company_id);
CREATE INDEX IF NOT EXISTS idx_rr_status ON report_runs(status);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.reports.advanced',        true, 'Advanced reporting with custom templates (Phase 3.10).', 'GLOBAL'),
  ('feature.reports.scheduled',       true, 'Scheduled report generation (Phase 3.10).', 'GLOBAL'),
  ('feature.reports.export.csv',      true, 'CSV export for reports (Phase 3.10).', 'GLOBAL'),
  ('feature.reports.export.pdf',      true, 'PDF export for reports (Phase 3.10).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_1: Encryption at Rest
-- ============================================================================
ALTER TABLE employees ADD COLUMN IF NOT EXISTS ssn_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS passport_number_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS national_id_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS personal_email_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS mobile_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS date_of_birth_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS blood_group_encrypted bytea;
ALTER TABLE employees ADD COLUMN IF NOT EXISTS marital_status_encrypted bytea;

CREATE TABLE IF NOT EXISTS encryption_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    key_name VARCHAR(100) NOT NULL UNIQUE,
    key_hash VARCHAR(128) NOT NULL,
    algorithm VARCHAR(50) NOT NULL DEFAULT 'AES-256-CBC',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    rotated_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(100)
);
INSERT INTO encryption_keys (key_name, key_hash, algorithm, is_active, created_by)
VALUES ('default', 'placeholder-hash', 'AES-256-CBC', TRUE, 'system')
ON CONFLICT (key_name) DO NOTHING;

CREATE TABLE IF NOT EXISTS encryption_audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    operation VARCHAR(20) NOT NULL,
    key_name VARCHAR(100) NOT NULL,
    performed_by VARCHAR(100),
    performed_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_encryption_audit_employee ON encryption_audit_log(employee_id);
CREATE INDEX IF NOT EXISTS idx_encryption_audit_field ON encryption_audit_log(field_name);
CREATE INDEX IF NOT EXISTS idx_encryption_audit_performed_at ON encryption_audit_log(performed_at);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.security.encryption', false, 'Enable encryption at rest for PII fields (Phase 4).', 'GLOBAL'),
  ('feature.security.encryption.audit', false, 'Log all encryption/decryption operations (Phase 4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_2: Succession Planning
-- ============================================================================
CREATE TABLE IF NOT EXISTS succession_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    position_id UUID NOT NULL,
    current_holder_id UUID,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    notes TEXT,
    created_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_succession_plans_company ON succession_plans(company_id);
CREATE INDEX IF NOT EXISTS idx_succession_plans_position ON succession_plans(position_id);
CREATE INDEX IF NOT EXISTS idx_succession_plans_status ON succession_plans(status);

CREATE TABLE IF NOT EXISTS succession_candidates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id UUID NOT NULL REFERENCES succession_plans(id) ON DELETE CASCADE,
    employee_id UUID NOT NULL,
    readiness_level VARCHAR(30) NOT NULL DEFAULT 'NOT_READY',
    potential_rating INTEGER CHECK (potential_rating BETWEEN 1 AND 5),
    performance_rating INTEGER CHECK (performance_rating BETWEEN 1 AND 5),
    estimated_timeline VARCHAR(100),
    development_actions TEXT,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_succession_candidates_plan ON succession_candidates(plan_id);
CREATE INDEX IF NOT EXISTS idx_succession_candidates_employee ON succession_candidates(employee_id);
CREATE INDEX IF NOT EXISTS idx_succession_candidates_readiness ON succession_candidates(readiness_level);

CREATE TABLE IF NOT EXISTS succession_review_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id UUID NOT NULL REFERENCES succession_plans(id) ON DELETE CASCADE,
    reviewer_id UUID NOT NULL,
    review_date TIMESTAMP NOT NULL DEFAULT NOW(),
    summary TEXT,
    decisions TEXT,
    next_review_date TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_succession_review_plan ON succession_review_history(plan_id);
CREATE INDEX IF NOT EXISTS idx_succession_review_date ON succession_review_history(review_date);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.succession.core', false, 'Enable succession planning module (Phase 4).', 'GLOBAL'),
  ('feature.succession.readiness', false, 'Enable talent readiness scoring (Phase 4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_3: Engagement Surveys
-- ============================================================================
CREATE TABLE IF NOT EXISTS engagement_surveys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    survey_type VARCHAR(30) NOT NULL DEFAULT 'ANNUAL',
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    anonymous BOOLEAN NOT NULL DEFAULT TRUE,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    created_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_engagement_surveys_company ON engagement_surveys(company_id);
CREATE INDEX IF NOT EXISTS idx_engagement_surveys_status ON engagement_surveys(status);
CREATE INDEX IF NOT EXISTS idx_engagement_surveys_type ON engagement_surveys(survey_type);

CREATE TABLE IF NOT EXISTS survey_questions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    survey_id UUID NOT NULL REFERENCES engagement_surveys(id) ON DELETE CASCADE,
    question_text TEXT NOT NULL,
    question_type VARCHAR(30) NOT NULL DEFAULT 'SCALE',
    options TEXT,
    scale_min INTEGER DEFAULT 1,
    scale_max INTEGER DEFAULT 5,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_survey_questions_survey ON survey_questions(survey_id);

CREATE TABLE IF NOT EXISTS survey_responses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    survey_id UUID NOT NULL REFERENCES engagement_surveys(id) ON DELETE CASCADE,
    employee_id UUID,
    submitted_at TIMESTAMP NOT NULL DEFAULT NOW(),
    is_complete BOOLEAN NOT NULL DEFAULT FALSE,
    completion_time_sec INTEGER
);
CREATE INDEX IF NOT EXISTS idx_survey_responses_survey ON survey_responses(survey_id);
CREATE INDEX IF NOT EXISTS idx_survey_responses_employee ON survey_responses(employee_id);

CREATE TABLE IF NOT EXISTS survey_answers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    response_id UUID NOT NULL REFERENCES survey_responses(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES survey_questions(id) ON DELETE CASCADE,
    answer_text TEXT,
    answer_numeric INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_survey_answers_response ON survey_answers(response_id);
CREATE INDEX IF NOT EXISTS idx_survey_answers_question ON survey_answers(question_id);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.engagement.surveys', false, 'Enable engagement survey module (Phase 4).', 'GLOBAL'),
  ('feature.engagement.pulse', false, 'Enable pulse survey quick check-ins (Phase 4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_4: Multi-Country Payroll
-- ============================================================================
CREATE TABLE IF NOT EXISTS country_payroll_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code VARCHAR(3) NOT NULL UNIQUE,
    country_name VARCHAR(100) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    currency_symbol VARCHAR(5),
    fiscal_year_start INTEGER DEFAULT 1,
    fiscal_year_end INTEGER DEFAULT 12,
    min_wage_hourly DECIMAL(10,2),
    max_insurable DECIMAL(12,2),
    work_week_days INTEGER DEFAULT 5,
    work_week_hours INTEGER DEFAULT 40,
    overtime_multiplier DECIMAL(4,2) DEFAULT 1.5,
    night_shift_premium DECIMAL(4,2) DEFAULT 0.25,
    holiday_premium DECIMAL(4,2) DEFAULT 2.0,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS country_tax_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code VARCHAR(3) NOT NULL REFERENCES country_payroll_profiles(country_code),
    tax_year INTEGER NOT NULL,
    bracket_name VARCHAR(100) NOT NULL,
    min_amount DECIMAL(12,2) NOT NULL,
    max_amount DECIMAL(12,2),
    tax_rate DECIMAL(6,4) NOT NULL,
    fixed_amount DECIMAL(10,2) DEFAULT 0,
    deduction_rules TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_country_tax_rules_country ON country_tax_rules(country_code);
CREATE INDEX IF NOT EXISTS idx_country_tax_rules_year ON country_tax_rules(tax_year);

CREATE TABLE IF NOT EXISTS country_social_contributions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code VARCHAR(3) NOT NULL REFERENCES country_payroll_profiles(country_code),
    contribution_year INTEGER NOT NULL,
    contribution_name VARCHAR(100) NOT NULL,
    employer_rate DECIMAL(6,4) NOT NULL DEFAULT 0,
    employee_rate DECIMAL(6,4) NOT NULL DEFAULT 0,
    max_base DECIMAL(12,2),
    min_base DECIMAL(12,2) DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_country_social_contributions_country ON country_social_contributions(country_code);

CREATE TABLE IF NOT EXISTS country_public_holidays (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code VARCHAR(3) NOT NULL REFERENCES country_payroll_profiles(country_code),
    holiday_year INTEGER NOT NULL,
    holiday_name VARCHAR(200) NOT NULL,
    holiday_date DATE NOT NULL,
    is_recurring BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_country_holidays_country ON country_public_holidays(country_code);
CREATE INDEX IF NOT EXISTS idx_country_holidays_year ON country_public_holidays(holiday_year);

INSERT INTO country_payroll_profiles (country_code, country_name, currency_code, currency_symbol, fiscal_year_start, fiscal_year_end, min_wage_hourly, overtime_multiplier, night_shift_premium, holiday_premium)
VALUES
    ('UAE', 'United Arab Emirates', 'AED', 'د.إ', 1, 12, NULL, 1.5, 0.25, 2.0),
    ('USA', 'United States', 'USD', '$', 1, 12, 7.25, 1.5, 0.0, 2.0),
    ('IND', 'India', 'INR', '₹', 4, 3, NULL, 2.0, 0.0, 2.0)
ON CONFLICT (country_code) DO NOTHING;

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.payroll.multi_country', false, 'Enable multi-country payroll configuration (Phase 4).', 'GLOBAL'),
  ('feature.payroll.tax_engine', false, 'Enable automated tax calculation engine (Phase 4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_5: Data Retention
-- ============================================================================
CREATE TABLE IF NOT EXISTS data_retention_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID,
    table_name VARCHAR(100) NOT NULL,
    retention_days INTEGER NOT NULL DEFAULT 365,
    archive_before_purge BOOLEAN NOT NULL DEFAULT TRUE,
    archive_table VARCHAR(100),
    column_to_check VARCHAR(100) NOT NULL DEFAULT 'created_at',
    where_clause TEXT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    last_purge_at TIMESTAMP,
    next_purge_at TIMESTAMP,
    purge_count INTEGER DEFAULT 0,
    created_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_retention_policies_company ON data_retention_policies(company_id);
CREATE INDEX IF NOT EXISTS idx_retention_policies_table ON data_retention_policies(table_name);
CREATE INDEX IF NOT EXISTS idx_retention_policies_next_purge ON data_retention_policies(next_purge_at);

CREATE TABLE IF NOT EXISTS data_retention_archive_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id UUID NOT NULL REFERENCES data_retention_policies(id) ON DELETE CASCADE,
    purge_batch_id UUID NOT NULL,
    records_archived INTEGER DEFAULT 0,
    records_purged INTEGER DEFAULT 0,
    started_at TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'RUNNING',
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_retention_archive_log_policy ON data_retention_archive_log(policy_id);
CREATE INDEX IF NOT EXISTS idx_retention_archive_log_status ON data_retention_archive_log(status);

INSERT INTO data_retention_policies (table_name, retention_days, archive_before_purge, column_to_check, enabled)
VALUES
    ('audit_logs', 730, TRUE, 'created_at', TRUE),
    ('login_attempts', 365, FALSE, 'created_at', TRUE),
    ('in_app_notifications', 90, FALSE, 'created_at', TRUE),
    ('survey_responses', 1095, TRUE, 'submitted_at', TRUE),
    ('encryption_audit_log', 365, FALSE, 'performed_at', TRUE),
    ('report_runs', 365, FALSE, 'created_at', TRUE),
    ('approval_history', 1095, TRUE, 'created_at', TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.retention.purge', false, 'Enable automated data purge (Phase 4).', 'GLOBAL'),
  ('feature.retention.archive', false, 'Enable data archiving before purge (Phase 4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_6: AI Recommendations
-- ============================================================================
CREATE TABLE IF NOT EXISTS ai_recommendation_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID,
    rule_name VARCHAR(200) NOT NULL,
    rule_category VARCHAR(50) NOT NULL,
    rule_description TEXT,
    trigger_condition TEXT NOT NULL,
    recommendation_text TEXT NOT NULL,
    priority INTEGER NOT NULL DEFAULT 5,
    confidence_threshold DECIMAL(4,3) DEFAULT 0.500,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_ai_rules_company ON ai_recommendation_rules(company_id);
CREATE INDEX IF NOT EXISTS idx_ai_rules_category ON ai_recommendation_rules(rule_category);
CREATE INDEX IF NOT EXISTS idx_ai_rules_priority ON ai_recommendation_rules(priority);

CREATE TABLE IF NOT EXISTS ai_recommendation_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rule_id UUID NOT NULL REFERENCES ai_recommendation_rules(id) ON DELETE SET NULL,
    employee_id UUID,
    recommendation TEXT NOT NULL,
    confidence_score DECIMAL(4,3),
    context_data TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'GENERATED',
    acted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_ai_logs_rule ON ai_recommendation_logs(rule_id);
CREATE INDEX IF NOT EXISTS idx_ai_logs_employee ON ai_recommendation_logs(employee_id);
CREATE INDEX IF NOT EXISTS idx_ai_logs_status ON ai_recommendation_logs(status);
CREATE INDEX IF NOT EXISTS idx_ai_logs_created ON ai_recommendation_logs(created_at);

INSERT INTO ai_recommendation_rules (rule_name, rule_category, rule_description, trigger_condition, recommendation_text, priority)
VALUES
    ('High Absence Alert', 'LEAVE', 'Flag employees with unusually high absence rate',
     '{"metric": "absence_rate", "operator": ">", "threshold": 0.15, "period_months": 3}',
     'Employee {employee_name} has an absence rate of {absence_rate}% in the last 3 months. Consider scheduling a wellness check.', 1),
    ('Performance Decline', 'PERFORMANCE', 'Detect declining performance trend',
     '{"metric": "performance_score_trend", "operator": "declining", "periods": 2}',
     'Employee {employee_name} has shown a declining performance trend over {periods} review cycles. Recommend a development plan.', 2),
    ('Flight Risk', 'RETENTION', 'Identify employees at risk of leaving',
     '{"signals": ["low_engagement", "no_promotion_3y", "market_salary_gap"], "min_signals": 2}',
     'Employee {employee_name} matches {signal_count} retention risk signals. Recommend a stay conversation.', 1),
    ('Training Overdue', 'TRAINING', 'Flag overdue mandatory training',
     '{"metric": "overdue_training_count", "operator": ">", "threshold": 0}',
     'Employee {employee_name} has {overdue_count} overdue training modules. Please complete them by the deadline.', 3),
    ('Succession Gap', 'SUCCESSION', 'Identify critical positions without succession candidates',
     '{"metric": "succession_coverage", "operator": "<", "threshold": 1.0}',
     'Position {position_name} has no succession candidates. Recommend identifying and developing potential successors.', 2)
ON CONFLICT DO NOTHING;

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.ai.recommendations', false, 'Enable rule-based AI recommendation engine (Phase 4).', 'GLOBAL'),
  ('feature.ai.insights', false, 'Enable AI-powered workforce insights (Phase 4).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_7: Attendance Late Minutes
-- ============================================================================
ALTER TABLE attendance_records ADD COLUMN IF NOT EXISTS late_minutes INTEGER DEFAULT 0;

-- ============================================================================
-- V3_9: Training Nominations Workflow
-- ============================================================================
CREATE TABLE IF NOT EXISTS training_nominations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    program_id UUID NOT NULL,
    nominated_by UUID,
    nomination_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'NOMINATED',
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

-- ============================================================================
-- V3_8: Expense Claims
-- ============================================================================
CREATE TABLE IF NOT EXISTS expense_claims (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    claim_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    receipt_url VARCHAR(500),
    expense_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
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

-- ============================================================================
-- V4_1: Employee of the Month Recognition & Bonus
-- ============================================================================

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

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.payroll.eotm', true, 'Enable Employee of the Month recognition and bonus (Phase 5.1).', 'GLOBAL'),
  ('feature.payroll.eotm.payslip', true, 'Show EOTM bonus on payslip (Phase 5.1).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V4_0: Configurable Payroll System
-- ============================================================================

-- Payroll Configurations
CREATE TABLE IF NOT EXISTS payroll_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    config_version VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT false,
    is_draft BOOLEAN NOT NULL DEFAULT true,
    effective_from TIMESTAMP,
    effective_to TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT uk_payroll_config_version UNIQUE (company_id, config_version)
);
CREATE INDEX IF NOT EXISTS idx_payroll_config_company ON payroll_configs(company_id);
CREATE INDEX IF NOT EXISTS idx_payroll_config_active ON payroll_configs(company_id, is_active);

-- Payroll Components (Allowances, Deductions, Employer Contributions)
CREATE TABLE IF NOT EXISTS payroll_components (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_id UUID NOT NULL REFERENCES payroll_configs(id) ON DELETE CASCADE,
    company_id UUID NOT NULL REFERENCES companies(id),
    component_type VARCHAR(50) NOT NULL, -- EARNING, DEDUCTION, EMPLOYER_CONTRIBUTION
    code VARCHAR(100) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    calculation_type VARCHAR(50) NOT NULL, -- FIXED, PERCENTAGE, FORMULA
    fixed_amount DECIMAL(12,2),
    percentage DECIMAL(5,2),
    formula TEXT, -- JSON-based formula expression
    is_taxable BOOLEAN NOT NULL DEFAULT true,
    is_statutory BOOLEAN NOT NULL DEFAULT false,
    display_order INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payroll_component UNIQUE (config_id, code)
);
CREATE INDEX IF NOT EXISTS idx_payroll_component_config ON payroll_components(config_id);
CREATE INDEX IF NOT EXISTS idx_payroll_component_type ON payroll_components(component_type);

-- Payroll Rules (Conditional logic)
CREATE TABLE IF NOT EXISTS payroll_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_id UUID NOT NULL REFERENCES payroll_configs(id) ON DELETE CASCADE,
    company_id UUID NOT NULL REFERENCES companies(id),
    rule_name VARCHAR(100) NOT NULL,
    description TEXT,
    rule_type VARCHAR(50) NOT NULL, -- CONDITION, FORMULA, OVERRIDE
    condition TEXT NOT NULL, -- JSON condition
    action TEXT NOT NULL, -- JSON action
    priority INTEGER NOT NULL DEFAULT 100,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_payroll_rule_config ON payroll_rules(config_id);
CREATE INDEX IF NOT EXISTS idx_payroll_rule_priority ON payroll_rules(config_id, priority);

-- Payroll Audit Logs
CREATE TABLE IF NOT EXISTS payroll_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    employee_id UUID NOT NULL REFERENCES employees(id),
    payroll_run_id UUID NOT NULL REFERENCES payroll_runs(id),
    component_code VARCHAR(100) NOT NULL,
    component_type VARCHAR(50) NOT NULL,
    calculated_value DECIMAL(12,2) NOT NULL,
    calculation_details TEXT, -- JSON: how the value was calculated
    applied_rule_id UUID,
    applied_rule_name VARCHAR(100),
    calculation_method VARCHAR(50) NOT NULL, -- FIXED, PERCENTAGE, FORMULA, RULE_ENGINE
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_payroll_audit_run ON payroll_audit_logs(payroll_run_id);
CREATE INDEX IF NOT EXISTS idx_payroll_audit_employee ON payroll_audit_logs(employee_id, month, year);
CREATE INDEX IF NOT EXISTS idx_payroll_audit_company ON payroll_audit_logs(company_id, month, year);

-- Payslips
CREATE TABLE IF NOT EXISTS payslips (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    employee_id UUID NOT NULL REFERENCES employees(id),
    payroll_run_id UUID NOT NULL REFERENCES payroll_runs(id),
    config_id UUID NOT NULL REFERENCES payroll_configs(id),
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    payslip_data TEXT NOT NULL, -- JSON: complete payslip breakdown
    gross_salary DECIMAL(12,2) NOT NULL,
    total_deductions DECIMAL(12,2) NOT NULL,
    net_salary DECIMAL(12,2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'GENERATED', -- GENERATED, APPROVED, DISPUTED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payslip UNIQUE (employee_id, month, year)
);
CREATE INDEX IF NOT EXISTS idx_payslip_company ON payslips(company_id, month, year);
CREATE INDEX IF NOT EXISTS idx_payslip_employee ON payslips(employee_id);
CREATE INDEX IF NOT EXISTS idx_payslip_run ON payslips(payroll_run_id);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.payroll.configurable', true, 'Enable configurable payroll calculation system (Phase 5).', 'GLOBAL'),
  ('feature.payroll.audit', true, 'Enable payroll audit trail (Phase 5).', 'GLOBAL'),
  ('feature.payroll.payslip', true, 'Enable payslip generation (Phase 5).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- ============================================================================
-- V3_9: Training Nominations Workflow
-- ============================================================================
CREATE TABLE IF NOT EXISTS training_nominations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    program_id UUID NOT NULL,
    nominated_by UUID,
    nomination_date TIMESTAMP NOT NULL DEFAULT NOW(),
    status VARCHAR(30) NOT NULL DEFAULT 'NOMINATED',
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

-- ============================================================================
-- V3_8: Expense Claims
-- ============================================================================
CREATE TABLE IF NOT EXISTS expense_claims (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    employee_id UUID NOT NULL,
    claim_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'USD',
    receipt_url VARCHAR(500),
    expense_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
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
