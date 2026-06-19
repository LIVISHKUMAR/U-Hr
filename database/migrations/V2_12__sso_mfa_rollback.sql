-- V2_12__sso_mfa_rollback.sql
DROP TABLE IF EXISTS user_mfa;
DROP TABLE IF EXISTS sso_providers;
DELETE FROM feature_flags WHERE key IN ('feature.sso','feature.sso.saml','feature.sso.oidc','feature.mfa','feature.mfa.totp','feature.mfa.backup');
