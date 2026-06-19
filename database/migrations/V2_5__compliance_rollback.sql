-- V2_5__compliance.sql rollback
DROP TABLE IF EXISTS data_subject_requests CASCADE;
DROP TABLE IF EXISTS data_export_requests CASCADE;
DELETE FROM feature_flags WHERE flag_key IN (
  'feature.compliance.export',
  'feature.compliance.dsr',
  'feature.compliance.retention'
);
