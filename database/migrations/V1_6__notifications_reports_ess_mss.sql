-- =====================================================================
-- Phase 1.6 — Notifications, Reports, ESS/MSS, Feature Flags
-- Adds:
--   * in_app_notifications – bell-icon inbox per user
--   * notification_preferences – per-channel per-event opt-in/out
--   * report_definitions – saved report metadata
--   * saved_reports – user-saved filter / report snapshots
-- Additive + idempotent.
-- =====================================================================

CREATE TABLE IF NOT EXISTS in_app_notifications (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  recipient_id      UUID NOT NULL,
  company_id        UUID REFERENCES companies(id) ON DELETE CASCADE,
  category          VARCHAR(40) NOT NULL DEFAULT 'INFO',
  priority          VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
  title             VARCHAR(255) NOT NULL,
  body              TEXT,
  icon              VARCHAR(80),
  link              VARCHAR(500),
  source_service    VARCHAR(80),
  source_entity     VARCHAR(80),
  source_id         UUID,
  is_read           BOOLEAN NOT NULL DEFAULT false,
  read_at           TIMESTAMP,
  delivered_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_inapp_category CHECK (category IN ('INFO','SUCCESS','WARNING','ERROR','ACTION_REQUIRED')),
  CONSTRAINT chk_inapp_priority CHECK (priority IN ('LOW','NORMAL','HIGH','URGENT'))
);
CREATE INDEX IF NOT EXISTS idx_inapp_recipient  ON in_app_notifications(recipient_id, delivered_at DESC);
CREATE INDEX IF NOT EXISTS idx_inapp_unread     ON in_app_notifications(recipient_id, is_read) WHERE is_read = false;
CREATE INDEX IF NOT EXISTS idx_inapp_source     ON in_app_notifications(source_service, source_entity, source_id);
CREATE INDEX IF NOT EXISTS idx_inapp_priority   ON in_app_notifications(recipient_id, priority) WHERE is_read = false;

CREATE TABLE IF NOT EXISTS notification_preferences (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id           UUID NOT NULL,
  event_key         VARCHAR(80) NOT NULL,
  channel_email     BOOLEAN NOT NULL DEFAULT true,
  channel_sms       BOOLEAN NOT NULL DEFAULT false,
  channel_in_app    BOOLEAN NOT NULL DEFAULT true,
  channel_push      BOOLEAN NOT NULL DEFAULT false,
  updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_notif_pref UNIQUE (user_id, event_key)
);
CREATE INDEX IF NOT EXISTS idx_notif_pref_user ON notification_preferences(user_id);

CREATE TABLE IF NOT EXISTS report_definitions (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code              VARCHAR(80) UNIQUE NOT NULL,
  name              VARCHAR(150) NOT NULL,
  description       TEXT,
  module            VARCHAR(40) NOT NULL,
  query_template    TEXT,
  columns           JSONB,
  default_filters   JSONB,
  is_active         BOOLEAN NOT NULL DEFAULT true,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_report_def_module ON report_definitions(module);

CREATE TABLE IF NOT EXISTS saved_reports (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id           UUID NOT NULL,
  report_code       VARCHAR(80) NOT NULL,
  name              VARCHAR(150) NOT NULL,
  filters           JSONB,
  schedule          VARCHAR(40),
  last_run_at       TIMESTAMP,
  created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_saved_reports_def FOREIGN KEY (report_code) REFERENCES report_definitions(code) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_saved_reports_user ON saved_reports(user_id);

-- Feature flag for 1.6
INSERT INTO feature_flags (flag_key, enabled, description, scope) VALUES
  ('feature.notifications.in_app', true,  'Persist in-app notifications (Phase 1.6).', 'GLOBAL'),
  ('feature.reports.basic',         true,  'Basic reporting endpoints in analytics-service (Phase 1.6).', 'GLOBAL'),
  ('feature.ess',                   true,  'Employee self-service pages wired to APIs (Phase 1.6).', 'GLOBAL'),
  ('feature.mss',                   true,  'Manager self-service pages wired to APIs (Phase 1.6).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;
