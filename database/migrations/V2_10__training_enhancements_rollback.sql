-- V2_10__training_enhancements_rollback.sql
DROP TABLE IF EXISTS training_nominations;
DROP TABLE IF EXISTS course_skill_tags;
DROP TABLE IF EXISTS training_programs;
DROP TABLE IF EXISTS courses;
DELETE FROM feature_flags WHERE key IN ('feature.training','feature.training.programs','feature.training.courses','feature.training.nominations');
