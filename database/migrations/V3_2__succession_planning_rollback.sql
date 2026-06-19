-- V3_2__succession_planning_rollback.sql
-- Removes succession planning tables.

DROP TABLE IF EXISTS succession_review_history;
DROP TABLE IF EXISTS succession_candidates;
DROP TABLE IF EXISTS succession_plans;

DELETE FROM feature_flags WHERE flag_key IN (
    'feature.succession.core',
    'feature.succession.readiness'
);
