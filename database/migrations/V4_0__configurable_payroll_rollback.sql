-- V4_0__configurable_payroll_rollback.sql
-- Rollback configurable payroll system

DROP TABLE IF EXISTS payslips;
DROP TABLE IF EXISTS payroll_audit_logs;
DROP TABLE IF EXISTS payroll_rules;
DROP TABLE IF EXISTS payroll_components;
DROP TABLE IF EXISTS payroll_configs;
