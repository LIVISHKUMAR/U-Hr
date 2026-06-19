-- Rollback for V1_4__leave_attendance_v2.sql
-- All steps are idempotent.

-- Drop FK columns first
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'shifts' AND column_name = 'late_grace_minutes') THEN
    ALTER TABLE shifts DROP COLUMN late_grace_minutes;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'shifts' AND column_name = 'weekend_days') THEN
    ALTER TABLE shifts DROP COLUMN weekend_days;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_balances' AND column_name = 'carry_forward_expiry') THEN
    ALTER TABLE leave_balances DROP COLUMN carry_forward_expiry;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_balances' AND column_name = 'last_accrual_date') THEN
    ALTER TABLE leave_balances DROP COLUMN last_accrual_date;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_balances' AND column_name = 'policy_id') THEN
    ALTER TABLE leave_balances DROP COLUMN policy_id;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_applications' AND column_name = 'holiday_days') THEN
    ALTER TABLE leave_applications DROP COLUMN holiday_days;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_applications' AND column_name = 'working_days') THEN
    ALTER TABLE leave_applications DROP COLUMN working_days;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_applications' AND column_name = 'workflow_status') THEN
    ALTER TABLE leave_applications DROP COLUMN workflow_status;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_applications' AND column_name = 'approval_request_id') THEN
    ALTER TABLE leave_applications DROP COLUMN approval_request_id;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'leave_applications' AND column_name = 'policy_id') THEN
    ALTER TABLE leave_applications DROP COLUMN policy_id;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'attendance_records' AND column_name = 'is_regularized') THEN
    ALTER TABLE attendance_records DROP COLUMN is_regularized;
  END IF;
  IF EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_name = 'attendance_records' AND column_name = 'regularization_id') THEN
    ALTER TABLE attendance_records DROP COLUMN regularization_id;
  END IF;
END$$;

DROP TABLE IF EXISTS leave_accrual_ledger CASCADE;
DROP TABLE IF EXISTS leave_policy_assignments CASCADE;
DROP TABLE IF EXISTS leave_policies CASCADE;
DROP TABLE IF EXISTS attendance_regularizations CASCADE;
DROP TABLE IF EXISTS holidays CASCADE;
DROP TABLE IF EXISTS holiday_calendars CASCADE;

DELETE FROM feature_flags WHERE flag_key IN (
  'feature.leave.policies',
  'feature.leave.accrual',
  'feature.leave.holidays',
  'feature.attendance.regularization',
  'feature.attendance.late_calc'
);
