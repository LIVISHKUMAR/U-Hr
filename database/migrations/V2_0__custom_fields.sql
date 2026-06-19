-- V2_0__custom_fields.sql
-- Phase 1.3 follow-up + Phase 2.0: tenant-defined custom attributes that can
-- be attached to any entity (employee, leave application, asset, etc).
-- All additive + idempotent.

CREATE TABLE IF NOT EXISTS entity_custom_field_defs (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  entity_type       VARCHAR(60) NOT NULL,                  -- 'EMPLOYEE', 'LEAVE_APPLICATION', etc
  field_key         VARCHAR(80) NOT NULL,                  -- machine name (snake_case)
  label             VARCHAR(120) NOT NULL,
  description       TEXT,
  data_type         VARCHAR(20) NOT NULL,                  -- TEXT | NUMBER | BOOLEAN | DATE | SELECT
  select_options    JSONB,                                 -- for SELECT
  is_required       BOOLEAN NOT NULL DEFAULT false,
  is_searchable     BOOLEAN NOT NULL DEFAULT false,
  display_order     INTEGER NOT NULL DEFAULT 0,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_ecfd UNIQUE (company_id, entity_type, field_key),
  CONSTRAINT chk_ecfd_type CHECK (data_type IN ('TEXT','NUMBER','BOOLEAN','DATE','SELECT'))
);
CREATE INDEX IF NOT EXISTS idx_ecfd_lookup ON entity_custom_field_defs(entity_type, is_active);

CREATE TABLE IF NOT EXISTS entity_custom_field_values (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  field_id          UUID NOT NULL REFERENCES entity_custom_field_defs(id) ON DELETE CASCADE,
  entity_id         UUID NOT NULL,                        -- PK of the target row
  value_text        TEXT,
  value_number      NUMERIC(20,4),
  value_boolean     BOOLEAN,
  value_date        DATE,
  value_select      VARCHAR(200),
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_ecfv UNIQUE (field_id, entity_id)
);
CREATE INDEX IF NOT EXISTS idx_ecfv_entity ON entity_custom_field_values(entity_id);
CREATE INDEX IF NOT EXISTS idx_ecfv_text   ON entity_custom_field_values(field_id, value_text);
CREATE INDEX IF NOT EXISTS idx_ecfv_num    ON entity_custom_field_values(field_id, value_number);

-- Feature flag for the module
INSERT INTO feature_flags (key, enabled, description, category, default_value)
VALUES ('feature.custom_fields', true, 'Enable tenant-defined custom fields on entities', 'GENERAL', true)
ON CONFLICT (key) DO NOTHING;
