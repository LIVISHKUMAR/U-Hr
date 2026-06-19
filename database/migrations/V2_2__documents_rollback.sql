-- V2_2__documents.sql rollback
DROP TABLE IF EXISTS document_audit_logs CASCADE;
DROP TABLE IF EXISTS document_access CASCADE;
DROP TABLE IF EXISTS document_versions CASCADE;
DROP TABLE IF EXISTS documents CASCADE;
DROP TABLE IF EXISTS retention_policies CASCADE;

DELETE FROM feature_flags WHERE flag_key IN (
  'feature.documents.v2',
  'feature.documents.access',
  'feature.documents.expiry_alerts'
);
