-- V3_7__attendance_late_minutes.sql
-- Adds late_minutes column to attendance_records.
-- All additive; idempotent.

ALTER TABLE attendance_records ADD COLUMN IF NOT EXISTS late_minutes INTEGER DEFAULT 0;
