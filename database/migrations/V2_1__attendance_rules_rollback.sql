-- V2_1__attendance_rules.sql rollback
DROP TABLE IF EXISTS late_policies CASCADE;
DROP TABLE IF EXISTS geo_fence_zones CASCADE;
DROP TABLE IF EXISTS overtime_rules CASCADE;
DROP TABLE IF EXISTS shift_assignments CASCADE;

DELETE FROM feature_flags WHERE flag_key IN (
  'feature.attendance.shifts',
  'feature.attendance.overtime',
  'feature.attendance.geo_fence'
);
