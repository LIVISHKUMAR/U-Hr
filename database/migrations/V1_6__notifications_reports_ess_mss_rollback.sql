-- Rollback for V1_6__notifications_reports_ess_mss.sql
DROP TABLE IF EXISTS saved_reports CASCADE;
DROP TABLE IF EXISTS report_definitions CASCADE;
DROP TABLE IF EXISTS notification_preferences CASCADE;
DROP TABLE IF EXISTS in_app_notifications CASCADE;

DELETE FROM feature_flags WHERE flag_key IN (
  'feature.notifications.in_app',
  'feature.reports.basic',
  'feature.ess',
  'feature.mss'
);
