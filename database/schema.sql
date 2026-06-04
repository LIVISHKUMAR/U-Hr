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
