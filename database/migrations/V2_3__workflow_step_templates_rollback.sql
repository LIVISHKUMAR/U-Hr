-- V2_3__workflow_step_templates.sql rollback
DROP TABLE IF EXISTS workflow_step_templates CASCADE;
DELETE FROM feature_flags WHERE flag_key = 'feature.approval.workflow_templates';
