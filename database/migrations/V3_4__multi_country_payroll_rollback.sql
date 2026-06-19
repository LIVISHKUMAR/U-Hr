-- V3_4__multi_country_payroll_rollback.sql
-- Removes multi-country payroll tables.

DROP TABLE IF EXISTS country_public_holidays;
DROP TABLE IF EXISTS country_social_contributions;
DROP TABLE IF EXISTS country_tax_rules;
DROP TABLE IF EXISTS country_payroll_profiles;

DELETE FROM feature_flags WHERE flag_key IN (
    'feature.payroll.multi_country',
    'feature.payroll.tax_engine'
);
