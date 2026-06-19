-- V4_1__employee_of_the_month_rollback.sql
-- Rollback Employee of the Month feature

ALTER TABLE payroll_runs DROP COLUMN IF EXISTS eotm_bonus;
DROP TABLE IF EXISTS employee_of_the_month;

DELETE FROM feature_flags WHERE flag_key IN ('feature.payroll.eotm', 'feature.payroll.eotm.payslip');
