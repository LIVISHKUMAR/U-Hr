-- V3_5__data_retention_rollback.sql
-- Removes data retention tables.

DROP TABLE IF EXISTS data_retention_archive_log;
DROP TABLE IF EXISTS data_retention_policies;

DELETE FROM feature_flags WHERE flag_key IN (
    'feature.retention.purge',
    'feature.retention.archive'
);
