-- V2_11__integrations.sql
-- Webhooks + API keys + feature flags

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.integrations',          true, 'Integration features (Phase 3.7).', 'GLOBAL'),
  ('feature.integrations.webhooks', true, 'Webhook event notifications (Phase 3.7).', 'GLOBAL'),
  ('feature.integrations.api_keys', true, 'API key management (Phase 3.7).', 'GLOBAL'),
  ('feature.integrations.erp',      true, 'ERP export stub (Phase 3.7).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

CREATE TABLE IF NOT EXISTS webhook_subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    url VARCHAR(500) NOT NULL,
    event_types TEXT NOT NULL,
    secret VARCHAR(200),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_wh_company ON webhook_subscriptions(company_id);

CREATE TABLE IF NOT EXISTS webhook_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    subscription_id UUID NOT NULL REFERENCES webhook_subscriptions(id) ON DELETE CASCADE,
    event_type VARCHAR(100) NOT NULL,
    payload TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    attempts INT DEFAULT 0,
    last_attempt_at TIMESTAMP,
    last_error TEXT,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_we_subscription ON webhook_events(subscription_id);
CREATE INDEX IF NOT EXISTS idx_we_status ON webhook_events(status);

CREATE TABLE IF NOT EXISTS api_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL,
    key_hash VARCHAR(200) NOT NULL,
    key_prefix VARCHAR(20) NOT NULL,
    scopes TEXT DEFAULT '*',
    is_active BOOLEAN DEFAULT true,
    expires_at TIMESTAMP,
    last_used_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_ak_company ON api_keys(company_id);
CREATE INDEX IF NOT EXISTS idx_ak_prefix ON api_keys(key_prefix);
