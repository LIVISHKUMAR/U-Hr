-- V3_6__ai_recommendations_rollback.sql
-- Removes AI recommendation tables.

DROP TABLE IF EXISTS ai_recommendation_logs;
DROP TABLE IF EXISTS ai_recommendation_rules;

DELETE FROM feature_flags WHERE flag_key IN (
    'feature.ai.recommendations',
    'feature.ai.insights'
);
