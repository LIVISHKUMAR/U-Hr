-- V3_7__attendance_late_minutes_rollback.sql
ALTER TABLE attendance_records DROP COLUMN IF EXISTS late_minutes;
