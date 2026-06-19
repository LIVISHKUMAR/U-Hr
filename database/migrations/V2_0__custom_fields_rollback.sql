-- V2_0__custom_fields_rollback.sql
DROP TABLE IF EXISTS entity_custom_field_values;
DROP TABLE IF EXISTS entity_custom_field_defs;
DELETE FROM feature_flags WHERE key = 'feature.custom_fields';
