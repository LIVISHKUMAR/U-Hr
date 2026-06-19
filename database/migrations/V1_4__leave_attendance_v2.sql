-- =====================================================================
-- Phase 1.4 — Leave & Attendance Basic Flow Completion
-- Adds:
--   * holiday_calendars           – per-company / per-location calendar
--   * holidays                    – individual holiday days
--   * attendance_regularizations  – request to correct attendance
--   * leave_policies              – configurable leave policy engine
--   * leave_policy_assignments    – policy → employee / dept / company
--   * leave_accrual_ledger        – auditable accrual history
-- Additive + idempotent: every CREATE / ALTER guarded with IF NOT EXISTS
-- or DO $$ ... $$ blocks. Safe to re-run.
-- =====================================================================

-- Holiday calendars --------------------------------------------------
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

-- Attendance regularizations -----------------------------------------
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

-- Leave policies -----------------------------------------------------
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

-- Leave accrual ledger (append-only audit trail) --------------------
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

-- Extend attendance_records with regularization linkage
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
END$$;

-- Extend leave_applications with policy + approval linkage
DO $$
BEGIN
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
END$$;

-- Extend leave_balances with policy + accrual metadata
DO $$
BEGIN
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
END$$;

-- Add shifts.weekend_days if missing
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'shifts' AND column_name = 'weekend_days') THEN
    ALTER TABLE shifts ADD COLUMN weekend_days VARCHAR(20) DEFAULT 'SAT,SUN';
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                 WHERE table_name = 'shifts' AND column_name = 'late_grace_minutes') THEN
    ALTER TABLE shifts ADD COLUMN late_grace_minutes INTEGER DEFAULT 15;
  END IF;
END$$;

-- Feature flags for 1.4
INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.leave.policies',     false, 'Use configurable leave_policies for accrual/carry-forward (Phase 1.4).', 'GLOBAL'),
  ('feature.leave.accrual',       false, 'Run scheduled accrual job (Phase 1.4).', 'GLOBAL'),
  ('feature.leave.holidays',      true,  'Apply holiday calendar when computing working days.', 'GLOBAL'),
  ('feature.attendance.regularization', true, 'Attendance regularization flow (Phase 1.4).', 'GLOBAL'),
  ('feature.attendance.late_calc', true,  'Compute isLate/workingHours from shift on check-in/check-out.', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
