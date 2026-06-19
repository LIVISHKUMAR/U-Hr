-- =====================================================================
-- V1_1__rbac_foundation_rollback.sql
-- Rollback for V1_1__rbac_foundation.sql
--
-- This script reverses the additive Phase 1.1 RBAC migration by dropping
-- the new tables. The legacy users.role column is untouched (it was never
-- removed by the forward migration). After rollback the system reverts to
-- the original single-role behaviour.
--
-- Run order (drop reverse-dependency first):
-- =====================================================================

SET client_min_messages TO warning;

DROP TABLE IF EXISTS password_reset_tokens CASCADE;
DROP TABLE IF EXISTS login_attempts        CASCADE;
DROP TABLE IF EXISTS access_scopes         CASCADE;
DROP TABLE IF EXISTS field_permissions     CASCADE;
DROP TABLE IF EXISTS user_roles            CASCADE;
DROP TABLE IF EXISTS role_permissions      CASCADE;
DROP TABLE IF EXISTS permissions           CASCADE;
DROP TABLE IF EXISTS roles                 CASCADE;
DROP TABLE IF EXISTS feature_flags         CASCADE;
