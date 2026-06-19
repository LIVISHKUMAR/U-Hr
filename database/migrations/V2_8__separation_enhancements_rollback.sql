-- V2_8__separation_enhancements_rollback.sql
DROP TABLE IF EXISTS final_settlements;
DROP TABLE IF EXISTS exit_interviews;
DROP TABLE IF EXISTS clearance_items;
DROP TABLE IF EXISTS separations;
DELETE FROM feature_flags WHERE key IN ('feature.separation','feature.separation.fnf','feature.separation.clearance','feature.separation.exit_interview');
