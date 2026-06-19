-- =====================================================================
-- V1_3__employee_master_rollback.sql
-- Drops the Phase 1.3 supporting tables in FK-safe order.
-- Existing employees / positions / departments / companies rows are
-- preserved.
-- =====================================================================

SET client_min_messages TO warning;

ALTER TABLE employee_job_details
  DROP CONSTRAINT IF EXISTS fk_emp_job_title,
  DROP CONSTRAINT IF EXISTS fk_emp_job_legal_entity,
  DROP CONSTRAINT IF EXISTS fk_emp_job_team,
  DROP CONSTRAINT IF EXISTS fk_emp_job_location;

DROP TABLE IF EXISTS employment_history;
DROP TABLE IF EXISTS reporting_lines;
DROP TABLE IF EXISTS employee_job_details;
DROP TABLE IF EXISTS employee_contact_details;
DROP TABLE IF EXISTS employee_personal_details;
DROP TABLE IF EXISTS job_titles;
DROP TABLE IF EXISTS teams;
DROP TABLE IF EXISTS legal_entities;
DROP TABLE IF EXISTS locations;
