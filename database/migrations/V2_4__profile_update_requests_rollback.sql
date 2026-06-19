-- V2_4__profile_update_requests.sql rollback
DROP TABLE IF EXISTS profile_update_requests CASCADE;
DELETE FROM feature_flags WHERE flag_key = 'feature.ess.profile_update';
