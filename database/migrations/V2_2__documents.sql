-- =====================================================
-- V2_2__documents.sql (Phase 2.3)
-- Full Document module: master, versioning, access control, expiry
-- =====================================================
CREATE TABLE IF NOT EXISTS documents (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(200) NOT NULL,
  description       TEXT,
  category          VARCHAR(60),                    -- POLICY, CONTRACT, ID_PROOF, OFFER_LETTER, OTHER
  owner_employee_id UUID REFERENCES employees(id) ON DELETE SET NULL,
  storage_provider  VARCHAR(20) NOT NULL DEFAULT 'LOCAL',  -- LOCAL | S3 | MINIO
  storage_path      TEXT,                            -- relative path / object key
  current_version   INTEGER NOT NULL DEFAULT 1,
  content_type      VARCHAR(80),
  size_bytes        BIGINT,
  is_confidential   BOOLEAN NOT NULL DEFAULT false,
  status            VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE | ARCHIVED | DELETED
  retention_until   DATE,
  expiry_date       DATE,
  tags              TEXT[],
  created_by        UUID,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_doc_status CHECK (status IN ('ACTIVE','ARCHIVED','DELETED'))
);
CREATE INDEX IF NOT EXISTS idx_doc_company     ON documents(company_id, status);
CREATE INDEX IF NOT EXISTS idx_doc_owner       ON documents(owner_employee_id);
CREATE INDEX IF NOT EXISTS idx_doc_category    ON documents(category);
CREATE INDEX IF NOT EXISTS idx_doc_expiry      ON documents(expiry_date) WHERE status = 'ACTIVE';

CREATE TABLE IF NOT EXISTS document_versions (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id       UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  version_number    INTEGER NOT NULL,
  storage_path      TEXT NOT NULL,
  file_name         VARCHAR(255) NOT NULL,
  content_type      VARCHAR(80),
  size_bytes        BIGINT,
  change_note       TEXT,
  uploaded_by       UUID,
  uploaded_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_doc_version UNIQUE (document_id, version_number)
);
CREATE INDEX IF NOT EXISTS idx_doc_version_doc ON document_versions(document_id, version_number DESC);

CREATE TABLE IF NOT EXISTS document_access (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id          UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  accessor_employee_id UUID REFERENCES employees(id) ON DELETE CASCADE,
  accessor_role        VARCHAR(60),                   -- alternatively grant by role
  access_type          VARCHAR(20) NOT NULL,          -- READ | WRITE | DELETE
  granted_by           UUID,
  granted_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at           TIMESTAMP,
  CONSTRAINT chk_access_type CHECK (access_type IN ('READ','WRITE','DELETE'))
);
CREATE INDEX IF NOT EXISTS idx_doc_access_doc   ON document_access(document_id);
CREATE INDEX IF NOT EXISTS idx_doc_access_emp   ON document_access(accessor_employee_id);

-- Retention policies (re-used by compliance)
CREATE TABLE IF NOT EXISTS retention_policies (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  name              VARCHAR(120) NOT NULL,
  category          VARCHAR(60),                    -- applies to all docs of this category
  retention_years   INTEGER NOT NULL DEFAULT 7,
  archive_after_years INTEGER DEFAULT 3,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Document audit log
CREATE TABLE IF NOT EXISTS document_audit_logs (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id       UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
  action            VARCHAR(40) NOT NULL,            -- CREATED | UPDATED | VIEWED | DOWNLOADED | ACCESS_GRANTED | ACCESS_REVOKED | DELETED
  actor_employee_id UUID,
  details           JSONB,
  occurred_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_doc_audit_doc   ON document_audit_logs(document_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_doc_audit_actor ON document_audit_logs(actor_employee_id, occurred_at DESC);

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.documents.v2',          true, 'Document module: master + versioning + access (Phase 2.3).', 'GLOBAL'),
  ('feature.documents.access',      true, 'Per-document access grants (Phase 2.3).', 'GLOBAL'),
  ('feature.documents.expiry_alerts', true, 'Expiring document alerts via in-app notification (Phase 2.3).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
