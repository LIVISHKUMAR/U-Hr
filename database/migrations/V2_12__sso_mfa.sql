-- V2_12__sso_mfa.sql
-- SSO provider configuration + TOTP/MFA per user

INSERT INTO feature_flags (flag_key, is_enabled, description, scope) VALUES
  ('feature.sso',           true, 'SSO provider configuration (Phase 3.8).', 'GLOBAL'),
  ('feature.sso.saml',      true, 'SAML 2.0 SSO support (Phase 3.8).', 'GLOBAL'),
  ('feature.sso.oidc',      true, 'OpenID Connect SSO support (Phase 3.8).', 'GLOBAL'),
  ('feature.mfa',           true, 'Multi-factor authentication (Phase 3.8).', 'GLOBAL'),
  ('feature.mfa.totp',      true, 'TOTP-based 2FA (Phase 3.8).', 'GLOBAL'),
  ('feature.mfa.backup',    true, 'MFA backup codes (Phase 3.8).', 'GLOBAL')
ON CONFLICT (flag_key) DO NOTHING;

CREATE TABLE IF NOT EXISTS sso_providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    name VARCHAR(80) NOT NULL,
    protocol VARCHAR(20) NOT NULL,
    client_id VARCHAR(300),
    client_secret VARCHAR(500),
    metadata_url VARCHAR(500),
    authorization_url VARCHAR(500),
    token_url VARCHAR(500),
    userinfo_url VARCHAR(500),
    issuer VARCHAR(300),
    redirect_uri VARCHAR(500),
    certificate TEXT,
    domain_hint VARCHAR(200),
    is_active BOOLEAN DEFAULT true,
    allow_idp_initiated BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sso_company ON sso_providers(company_id);
CREATE INDEX IF NOT EXISTS idx_sso_domain ON sso_providers(domain_hint);

CREATE TABLE IF NOT EXISTS user_mfa (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    mfa_type VARCHAR(30) NOT NULL DEFAULT 'TOTP',
    totp_secret VARCHAR(200),
    totp_issuer VARCHAR(100) DEFAULT 'U Hr',
    totp_account VARCHAR(200),
    is_enabled BOOLEAN DEFAULT false,
    is_verified BOOLEAN DEFAULT false,
    backup_codes TEXT,
    last_used_at TIMESTAMP,
    failed_attempts INT DEFAULT 0,
    locked_until TIMESTAMP,
    created_at TIMESTAMP DEFAULT now(),
    updated_at TIMESTAMP DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_mfa_user ON user_mfa(user_id);
