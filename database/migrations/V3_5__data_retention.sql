-- V3_5__data_retention.sql
-- Automated data retention and purge policies.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flags: feature.retention.purge, feature.retention.archive

CREATE TABLE IF NOT EXISTS data_retention_policies (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id          UUID,
    table_name          VARCHAR(100) NOT NULL,
    retention_days      INTEGER NOT NULL DEFAULT 365,
    archive_before_purge BOOLEAN NOT NULL DEFAULT TRUE,
    archive_table       VARCHAR(100), -- Target archive table name
    column_to_check     VARCHAR(100) NOT NULL DEFAULT 'created_at',
    where_clause        TEXT, -- Optional SQL WHERE for selective purge
    enabled             BOOLEAN NOT NULL DEFAULT TRUE,
    last_purge_at       TIMESTAMP,
    next_purge_at       TIMESTAMP,
    purge_count         INTEGER DEFAULT 0,
    created_by          VARCHAR(100),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_retention_policies_company ON data_retention_policies(company_id);
CREATE INDEX IF NOT EXISTS idx_retention_policies_table ON data_retention_policies(table_name);
CREATE INDEX IF NOT EXISTS idx_retention_policies_next_purge ON data_retention_policies(next_purge_at);

CREATE TABLE IF NOT EXISTS data_retention_archive_log (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    policy_id           UUID NOT NULL REFERENCES data_retention_policies(id) ON DELETE CASCADE,
    purge_batch_id      UUID NOT NULL,
    records_archived    INTEGER DEFAULT 0,
    records_purged      INTEGER DEFAULT 0,
    started_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at        TIMESTAMP,
    status              VARCHAR(20) NOT NULL DEFAULT 'RUNNING', -- RUNNING, COMPLETED, FAILED
    error_message       TEXT,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_retention_archive_log_policy ON data_retention_archive_log(policy_id);
CREATE INDEX IF NOT EXISTS idx_retention_archive_log_status ON data_retention_archive_log(status);

-- ============================================================================
-- Seed default retention policies
-- ============================================================================
INSERT INTO data_retention_policies (table_name, retention_days, archive_before_purge, column_to_check, enabled)
VALUES
    ('audit_logs', 730, TRUE, 'created_at', TRUE),
    ('login_attempts', 365, FALSE, 'created_at', TRUE),
    ('in_app_notifications', 90, FALSE, 'created_at', TRUE),
    ('survey_responses', 1095, TRUE, 'submitted_at', TRUE),
    ('encryption_audit_log', 365, FALSE, 'performed_at', TRUE),
    ('report_runs', 365, FALSE, 'created_at', TRUE),
    ('approval_history', 1095, TRUE, 'created_at', TRUE)
ON CONFLICT DO NOTHING;

-- Feature flags
INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.retention.purge', 'Enable automated data purge', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;

INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.retention.archive', 'Enable data archiving before purge', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;
