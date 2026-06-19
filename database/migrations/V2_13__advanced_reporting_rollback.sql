-- V2_13__advanced_reporting_rollback.sql
DROP TABLE IF EXISTS report_runs;
DROP TABLE IF EXISTS scheduled_reports;
DROP TABLE IF EXISTS report_templates;
DELETE FROM feature_flags WHERE key IN ('feature.reports.advanced','feature.reports.scheduled','feature.reports.export.csv','feature.reports.export.pdf');
