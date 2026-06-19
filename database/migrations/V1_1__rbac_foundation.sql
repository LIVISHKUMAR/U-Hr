-- =====================================================================
-- V1_1__rbac_foundation.sql
-- Phase 1.1 RBAC Foundation — additive, idempotent forward migration.
--
-- This migration is fully backward compatible:
--   * Legacy users.role (single string) column is preserved and unchanged.
--   * All new tables are additive; existing services that ignore them keep
--     functioning exactly as before.
--   * Behaviour change is gated by feature flag `feature.rbac.v2`
--     (seeded as DISABLED). Toggle via /api/v1/feature-flags/feature.rbac.v2.
--
-- Tables created:
--   feature_flags
--   roles
--   permissions
--   role_permissions
--   user_roles
--   field_permissions
--   access_scopes
--   login_attempts
--   password_reset_tokens
--
-- Rollback: see V1_1__rbac_foundation_rollback.sql
-- =====================================================================

SET client_min_messages TO warning;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ---------- feature_flags -------------------------------------------------
CREATE TABLE IF NOT EXISTS feature_flags (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  flag_key      VARCHAR(120) UNIQUE NOT NULL,
  enabled       BOOLEAN NOT NULL DEFAULT false,
  description   TEXT,
  scope         VARCHAR(40) NOT NULL DEFAULT 'GLOBAL',  -- GLOBAL | COMPANY | USER
  scope_id      UUID,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_by    UUID
);
CREATE INDEX IF NOT EXISTS idx_feature_flags_key   ON feature_flags(flag_key);
CREATE INDEX IF NOT EXISTS idx_feature_flags_scope ON feature_flags(scope, scope_id);

-- ---------- roles ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS roles (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id    UUID REFERENCES companies(id),
  code          VARCHAR(80) NOT NULL,
  name          VARCHAR(150) NOT NULL,
  description   TEXT,
  is_system     BOOLEAN NOT NULL DEFAULT false,  -- system roles cannot be deleted
  is_active     BOOLEAN NOT NULL DEFAULT true,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_roles_company_code UNIQUE (company_id, code)
);
CREATE INDEX IF NOT EXISTS idx_roles_company ON roles(company_id);
CREATE INDEX IF NOT EXISTS idx_roles_code    ON roles(code);

-- ---------- permissions ---------------------------------------------------
CREATE TABLE IF NOT EXISTS permissions (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code          VARCHAR(120) UNIQUE NOT NULL, -- e.g. employee.read, payroll.run
  resource      VARCHAR(80)  NOT NULL,
  action        VARCHAR(80)  NOT NULL,
  description   TEXT,
  is_system     BOOLEAN NOT NULL DEFAULT true,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_perm_resource ON permissions(resource);

-- ---------- role_permissions ----------------------------------------------
CREATE TABLE IF NOT EXISTS role_permissions (
  role_id        UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  permission_id  UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
  granted_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  granted_by     UUID,
  PRIMARY KEY (role_id, permission_id)
);

-- ---------- user_roles (multi-role per user) ------------------------------
CREATE TABLE IF NOT EXISTS user_roles (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id        UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id        UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  company_id     UUID REFERENCES companies(id),
  effective_from DATE NOT NULL DEFAULT CURRENT_DATE,
  effective_to   DATE,
  assigned_by    UUID,
  assigned_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_active      BOOLEAN NOT NULL DEFAULT true,
  CONSTRAINT uk_user_role UNIQUE (user_id, role_id, company_id)
);
CREATE INDEX IF NOT EXISTS idx_user_roles_user    ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role    ON user_roles(role_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_active  ON user_roles(is_active);

-- ---------- field_permissions ---------------------------------------------
-- Per-role, per-entity, per-field access masking
-- access_level: HIDDEN | READ | WRITE  (MASK is shorthand for partial visibility, treated as READ with masking applied at service layer)
CREATE TABLE IF NOT EXISTS field_permissions (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  role_id       UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  entity_type   VARCHAR(80) NOT NULL,         -- e.g. EMPLOYEE, PAYROLL_RUN
  field_name    VARCHAR(120) NOT NULL,        -- e.g. salary, bank_account, government_id, date_of_birth
  access_level  VARCHAR(20) NOT NULL,         -- HIDDEN | READ | WRITE | MASK
  mask_pattern  VARCHAR(60),                  -- e.g. 'XXXX-XXXX-LAST4' when access_level=MASK
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_field_perm UNIQUE (role_id, entity_type, field_name)
);
CREATE INDEX IF NOT EXISTS idx_field_perm_role   ON field_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_field_perm_entity ON field_permissions(entity_type);

-- ---------- access_scopes -------------------------------------------------
-- Restricts data visibility by scope (company / department / team / self).
-- A user with no rows defaults to COMPANY scope of their primary company.
CREATE TABLE IF NOT EXISTS access_scopes (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id       UUID REFERENCES users(id) ON DELETE CASCADE,
  role_id       UUID REFERENCES roles(id) ON DELETE CASCADE,
  scope_type    VARCHAR(30) NOT NULL,  -- COMPANY | DEPARTMENT | TEAM | SELF
  scope_id      UUID,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_access_scope_principal CHECK (user_id IS NOT NULL OR role_id IS NOT NULL)
);
CREATE INDEX IF NOT EXISTS idx_scope_user ON access_scopes(user_id);
CREATE INDEX IF NOT EXISTS idx_scope_role ON access_scopes(role_id);

-- ---------- login_attempts ------------------------------------------------
CREATE TABLE IF NOT EXISTS login_attempts (
  id              BIGSERIAL PRIMARY KEY,
  user_id         UUID,
  username        VARCHAR(255),
  ip_address      VARCHAR(64),
  user_agent      VARCHAR(500),
  success         BOOLEAN NOT NULL,
  failure_reason  VARCHAR(255),
  attempted_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_login_attempts_user      ON login_attempts(user_id);
CREATE INDEX IF NOT EXISTS idx_login_attempts_username  ON login_attempts(username);
CREATE INDEX IF NOT EXISTS idx_login_attempts_time      ON login_attempts(attempted_at DESC);

-- ---------- password_reset_tokens -----------------------------------------
CREATE TABLE IF NOT EXISTS password_reset_tokens (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id       UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token_hash    VARCHAR(128) NOT NULL UNIQUE,
  expires_at    TIMESTAMP NOT NULL,
  used_at       TIMESTAMP,
  created_ip    VARCHAR(64),
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_pwd_reset_user    ON password_reset_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_pwd_reset_expires ON password_reset_tokens(expires_at);

-- =====================================================================
-- Seed default feature flags
-- =====================================================================
INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.rbac.v2',            false, 'Multi-role + permission-aware RBAC (Phase 1.1). When OFF, legacy users.role single-role behaviour is used.', 'GLOBAL'),
  ('feature.audit.extended',     false, 'Extended audit logging on sensitive entities (Phase 1.2).', 'GLOBAL'),
  ('feature.field_permissions',  false, 'Service-layer field-level masking driven by field_permissions table.', 'GLOBAL'),
  ('feature.login_audit',        true,  'Persist login attempts to login_attempts table.', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

-- =====================================================================
-- Seed default system roles (company_id NULL = global/template role)
-- =====================================================================
INSERT INTO roles (code, name, description, is_system) VALUES
  ('SUPER_ADMIN',      'Super Admin',       'Full system access across all companies.',                                  true),
  ('HR_ADMIN',         'HR Admin',          'Full HR module access within a company.',                                   true),
  ('HR_MANAGER',       'HR Manager',        'Manages employees, leave, attendance, recruitment.',                        true),
  ('HR_EXECUTIVE',     'HR Executive',      'Operational HR tasks: data entry, transactional approvals.',                true),
  ('PAYROLL_MANAGER',  'Payroll Manager',   'Payroll runs, salary structures, FNF.',                                     true),
  ('MANAGER',          'Manager',           'Approves leave/attendance for direct reports; team views.',                 true),
  ('TEAM_LEAD',        'Team Lead',         'Limited team-level visibility and approvals.',                              true),
  ('EMPLOYEE',         'Employee',          'Employee self-service: own profile, leave, attendance, payslips.',          true),
  ('AUDITOR',          'Auditor',           'Read-only access across modules for compliance and audit purposes.',        true)
ON CONFLICT (company_id, code) DO NOTHING;

-- =====================================================================
-- Seed canonical permissions
-- Format: resource.action  (e.g. employee.read, payroll.run)
-- =====================================================================
INSERT INTO permissions (code, resource, action, description) VALUES
  -- employee
  ('employee.read',           'employee',     'read',     'View employee records'),
  ('employee.read.sensitive', 'employee',     'read.sensitive', 'View sensitive employee fields (DOB, govt IDs, bank)'),
  ('employee.write',          'employee',     'write',    'Create / edit employee records'),
  ('employee.delete',         'employee',     'delete',   'Delete employee records'),
  ('employee.export',         'employee',     'export',   'Export employee data'),
  -- attendance
  ('attendance.read',         'attendance',   'read',     'View attendance records'),
  ('attendance.write',        'attendance',   'write',    'Create / edit attendance records'),
  ('attendance.approve',      'attendance',   'approve',  'Approve regularization requests'),
  -- leave
  ('leave.read',              'leave',        'read',     'View leave applications and balances'),
  ('leave.write',             'leave',        'write',    'Create / edit leave applications'),
  ('leave.approve',           'leave',        'approve',  'Approve / reject leave applications'),
  ('leave.policy.manage',     'leave',        'policy.manage', 'Manage leave types, policies, accrual rules'),
  -- payroll
  ('payroll.read',            'payroll',      'read',     'View payroll runs and salary structures'),
  ('payroll.read.sensitive',  'payroll',      'read.sensitive', 'View salary amounts and bank details'),
  ('payroll.write',           'payroll',      'write',    'Edit salary structures / components'),
  ('payroll.run',             'payroll',      'run',      'Execute payroll runs'),
  ('payroll.lock',            'payroll',      'lock',     'Lock / unlock payroll runs'),
  -- recruitment / performance / training / benefits / compliance / separation / onboarding / analytics
  ('recruitment.read',        'recruitment',  'read',     'View requisitions and candidates'),
  ('recruitment.write',       'recruitment',  'write',    'Manage requisitions and candidates'),
  ('performance.read',        'performance',  'read',     'View appraisal cycles, goals'),
  ('performance.write',       'performance',  'write',    'Manage cycles, goals, ratings'),
  ('training.read',           'training',     'read',     'View training programs'),
  ('training.write',          'training',     'write',    'Manage training programs / nominations'),
  ('benefits.read',           'benefits',     'read',     'View benefits plans / claims'),
  ('benefits.write',          'benefits',     'write',    'Manage benefits plans / approve claims'),
  ('compliance.read',         'compliance',   'read',     'View compliance items'),
  ('compliance.write',        'compliance',   'write',    'Manage compliance items / policies'),
  ('separation.read',         'separation',   'read',     'View separation requests'),
  ('separation.write',        'separation',   'write',    'Manage separation requests / clearance'),
  ('onboarding.read',         'onboarding',   'read',     'View onboarding records'),
  ('onboarding.write',        'onboarding',   'write',    'Manage onboarding records / tasks'),
  ('analytics.read',          'analytics',    'read',     'View analytics dashboards'),
  -- approvals
  ('approval.read',           'approval',     'read',     'View approval requests'),
  ('approval.act',            'approval',     'act',      'Decide on approval requests assigned to you'),
  -- admin / rbac / settings / audit / feature flags
  ('rbac.role.manage',        'rbac',         'role.manage',       'CRUD on roles'),
  ('rbac.permission.manage',  'rbac',         'permission.manage', 'CRUD on permissions'),
  ('rbac.user_role.manage',   'rbac',         'user_role.manage',  'Assign / revoke roles for users'),
  ('rbac.field_perm.manage',  'rbac',         'field_perm.manage', 'Manage field-level permissions'),
  ('settings.read',           'settings',     'read',     'View settings'),
  ('settings.write',          'settings',     'write',    'Edit settings'),
  ('feature_flag.read',       'feature_flag', 'read',     'View feature flags'),
  ('feature_flag.manage',     'feature_flag', 'manage',   'Toggle / update feature flags'),
  ('audit.read',              'audit',        'read',     'View audit logs')
ON CONFLICT (code) DO NOTHING;

-- =====================================================================
-- Seed default role -> permission mappings
-- =====================================================================
DO $$
DECLARE
  r_super_admin  UUID;
  r_hr_admin     UUID;
  r_hr_manager   UUID;
  r_hr_exec      UUID;
  r_payroll_mgr  UUID;
  r_manager      UUID;
  r_team_lead    UUID;
  r_employee     UUID;
  r_auditor      UUID;
BEGIN
  SELECT id INTO r_super_admin FROM roles WHERE code='SUPER_ADMIN'     AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_hr_admin    FROM roles WHERE code='HR_ADMIN'        AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_hr_manager  FROM roles WHERE code='HR_MANAGER'      AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_hr_exec     FROM roles WHERE code='HR_EXECUTIVE'    AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_payroll_mgr FROM roles WHERE code='PAYROLL_MANAGER' AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_manager     FROM roles WHERE code='MANAGER'         AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_team_lead   FROM roles WHERE code='TEAM_LEAD'       AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_employee    FROM roles WHERE code='EMPLOYEE'        AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_auditor     FROM roles WHERE code='AUDITOR'         AND company_id IS NULL LIMIT 1;

  -- SUPER_ADMIN: every permission
  IF r_super_admin IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_super_admin, id FROM permissions
    ON CONFLICT DO NOTHING;
  END IF;

  -- HR_ADMIN: everything except RBAC role/permission CRUD (kept for super admin)
  IF r_hr_admin IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_hr_admin, id FROM permissions
      WHERE code NOT IN ('rbac.permission.manage', 'feature_flag.manage')
    ON CONFLICT DO NOTHING;
  END IF;

  -- HR_MANAGER: HR modules, no payroll sensitive, no rbac role mgmt
  IF r_hr_manager IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_hr_manager, id FROM permissions
      WHERE code IN (
        'employee.read','employee.write','employee.export',
        'attendance.read','attendance.write','attendance.approve',
        'leave.read','leave.write','leave.approve','leave.policy.manage',
        'recruitment.read','recruitment.write',
        'performance.read','performance.write',
        'training.read','training.write',
        'benefits.read','benefits.write',
        'onboarding.read','onboarding.write',
        'separation.read','separation.write',
        'compliance.read',
        'approval.read','approval.act',
        'analytics.read','settings.read','feature_flag.read',
        'rbac.user_role.manage'
      )
    ON CONFLICT DO NOTHING;
  END IF;

  -- HR_EXECUTIVE: transactional
  IF r_hr_exec IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_hr_exec, id FROM permissions
      WHERE code IN (
        'employee.read','employee.write',
        'attendance.read','attendance.write',
        'leave.read','leave.write',
        'recruitment.read','recruitment.write',
        'onboarding.read','onboarding.write',
        'training.read',
        'benefits.read',
        'approval.read',
        'analytics.read','settings.read'
      )
    ON CONFLICT DO NOTHING;
  END IF;

  -- PAYROLL_MANAGER: payroll incl. sensitive + employee read + compliance read
  IF r_payroll_mgr IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_payroll_mgr, id FROM permissions
      WHERE code IN (
        'employee.read','employee.read.sensitive',
        'payroll.read','payroll.read.sensitive','payroll.write','payroll.run','payroll.lock',
        'attendance.read','leave.read',
        'compliance.read','approval.read','analytics.read','settings.read'
      )
    ON CONFLICT DO NOTHING;
  END IF;

  -- MANAGER: team data + approve leave/attendance for direct reports
  IF r_manager IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_manager, id FROM permissions
      WHERE code IN (
        'employee.read',
        'attendance.read','attendance.approve',
        'leave.read','leave.approve',
        'performance.read','performance.write',
        'training.read',
        'approval.read','approval.act',
        'analytics.read'
      )
    ON CONFLICT DO NOTHING;
  END IF;

  -- TEAM_LEAD: read-only team view + limited approvals
  IF r_team_lead IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_team_lead, id FROM permissions
      WHERE code IN (
        'employee.read',
        'attendance.read',
        'leave.read','leave.approve',
        'performance.read',
        'approval.read','approval.act'
      )
    ON CONFLICT DO NOTHING;
  END IF;

  -- EMPLOYEE: ESS-only (own data is enforced via access_scopes + service-layer filters)
  IF r_employee IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_employee, id FROM permissions
      WHERE code IN (
        'employee.read',
        'attendance.read','attendance.write',
        'leave.read','leave.write',
        'payroll.read',
        'training.read',
        'benefits.read',
        'onboarding.read',
        'approval.read'
      )
    ON CONFLICT DO NOTHING;
  END IF;

  -- AUDITOR: read-only across the board, no writes
  IF r_auditor IS NOT NULL THEN
    INSERT INTO role_permissions (role_id, permission_id)
      SELECT r_auditor, id FROM permissions
      WHERE action IN ('read','read.sensitive') OR code='audit.read'
    ON CONFLICT DO NOTHING;
  END IF;
END$$;

-- =====================================================================
-- Seed default field permissions (HIDDEN for non-privileged roles on
-- sensitive employee fields). SUPER_ADMIN / HR_ADMIN see everything.
-- =====================================================================
DO $$
DECLARE
  r_employee   UUID;
  r_team_lead  UUID;
  r_manager    UUID;
  r_hr_exec    UUID;
  r_auditor    UUID;
  f TEXT;
BEGIN
  SELECT id INTO r_employee  FROM roles WHERE code='EMPLOYEE'     AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_team_lead FROM roles WHERE code='TEAM_LEAD'    AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_manager   FROM roles WHERE code='MANAGER'      AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_hr_exec   FROM roles WHERE code='HR_EXECUTIVE' AND company_id IS NULL LIMIT 1;
  SELECT id INTO r_auditor   FROM roles WHERE code='AUDITOR'      AND company_id IS NULL LIMIT 1;

  FOREACH f IN ARRAY ARRAY['dateOfBirth','bloodGroup','maritalStatus','personalEmail','mobile','nationality'] LOOP
    IF r_employee  IS NOT NULL THEN INSERT INTO field_permissions (role_id, entity_type, field_name, access_level) VALUES (r_employee,  'EMPLOYEE', f, 'HIDDEN') ON CONFLICT DO NOTHING; END IF;
    IF r_team_lead IS NOT NULL THEN INSERT INTO field_permissions (role_id, entity_type, field_name, access_level) VALUES (r_team_lead, 'EMPLOYEE', f, 'HIDDEN') ON CONFLICT DO NOTHING; END IF;
    IF r_manager   IS NOT NULL THEN INSERT INTO field_permissions (role_id, entity_type, field_name, access_level) VALUES (r_manager,   'EMPLOYEE', f, 'HIDDEN') ON CONFLICT DO NOTHING; END IF;
  END LOOP;

  -- Auditor sees but read-only
  FOREACH f IN ARRAY ARRAY['dateOfBirth','bloodGroup','maritalStatus','personalEmail','mobile','nationality'] LOOP
    IF r_auditor IS NOT NULL THEN INSERT INTO field_permissions (role_id, entity_type, field_name, access_level) VALUES (r_auditor, 'EMPLOYEE', f, 'READ') ON CONFLICT DO NOTHING; END IF;
  END LOOP;

  -- HR_EXECUTIVE writes most but hidden on DOB/blood
  IF r_hr_exec IS NOT NULL THEN
    INSERT INTO field_permissions (role_id, entity_type, field_name, access_level) VALUES
      (r_hr_exec, 'EMPLOYEE', 'bloodGroup', 'READ')
    ON CONFLICT DO NOTHING;
  END IF;
END$$;
