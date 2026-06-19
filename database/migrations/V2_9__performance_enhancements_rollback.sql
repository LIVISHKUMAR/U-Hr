-- V2_9__performance_enhancements_rollback.sql
DROP TABLE IF EXISTS competency_assessments;
DROP TABLE IF EXISTS competencies;
DROP TABLE IF EXISTS performance_feedback;
DROP TABLE IF EXISTS appraisals;
DROP TABLE IF EXISTS goals;
DROP TABLE IF EXISTS appraisal_cycles;
DELETE FROM feature_flags WHERE key IN ('feature.performance','feature.performance.goals','feature.performance.appraisals','feature.performance.feedback','feature.performance.competency');
