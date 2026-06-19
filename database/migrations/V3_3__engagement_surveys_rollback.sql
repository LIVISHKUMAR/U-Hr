-- V3_3__engagement_surveys_rollback.sql
-- Removes engagement survey tables.

DROP TABLE IF EXISTS survey_answers;
DROP TABLE IF EXISTS survey_responses;
DROP TABLE IF EXISTS survey_questions;
DROP TABLE IF EXISTS engagement_surveys;

DELETE FROM feature_flags WHERE flag_key IN (
    'feature.engagement.surveys',
    'feature.engagement.pulse'
);
