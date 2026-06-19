-- V2_7__onboarding_enhancements_rollback.sql
DROP TABLE IF EXISTS onboarding_task_templates;
DROP TABLE IF EXISTS onboarding_documents;
DROP TABLE IF EXISTS onboarding_tasks;
DROP TABLE IF EXISTS onboarding_records;
DELETE FROM feature_flags WHERE key IN ('feature.onboarding','feature.onboarding.task_templates','feature.onboarding.checklist');
