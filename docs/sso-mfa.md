# SSO & MFA Module (Phase 3.8)

Single Sign-On provider configuration and Multi-Factor Authentication (TOTP 2FA).

## Feature Flags

| Flag | Default | Description |
|------|---------|-------------|
| `feature.sso` | true | SSO provider configuration. |
| `feature.sso.saml` | true | SAML 2.0 SSO support. |
| `feature.sso.oidc` | true | OpenID Connect SSO support. |
| `feature.mfa` | true | Multi-factor authentication. |
| `feature.mfa.totp` | true | TOTP-based 2FA. |
| `feature.mfa.backup` | true | MFA backup codes. |

## Database Schema

New tables in `V2_12__sso_mfa.sql`:

- **sso_providers** – SAML/OIDC config per company (issuer, client ID/secret, endpoints, domain hint, certificate).
- **user_mfa** – Per-user MFA settings (TOTP secret, enabled/verified status, backup codes, lockout).

## REST API

Base path: `/api/v1/auth/sso`

### SSO Providers

| Method | Path | Description |
|--------|------|-------------|
| GET | `/providers?companyId=` | List active providers |
| GET | `/providers/{id}` | Get one provider |
| POST | `/providers` | Create provider |
| PUT | `/providers/{id}` | Update provider |
| DELETE | `/providers/{id}` | Delete provider |
| GET | `/resolve?email=` | Resolve SSO provider by email domain |

### MFA

| Method | Path | Description |
|--------|------|-------------|
| GET | `/mfa/status?userId=` | Get MFA status |
| POST | `/mfa/enable?userId=&type=TOTP` | Enable MFA (returns secret) |
| POST | `/mfa/verify?userId=` | Verify setup with 6-digit code |
| POST | `/mfa/disable?userId=` | Disable MFA |
| POST | `/mfa/validate?userId=` | Validate MFA code (login step) |
| GET | `/mfa/totp-uri?userId=` | Get TOTP URI for QR code |

## Frontend

### Pages

- `/sso-mfa` – SsoMfaPage with 2 tabs:
  - **SSO Providers** – CRUD table, create modal with OIDC/SAML fields, domain resolution.
  - **Multi-Factor Auth** – Status display, enable/disable, TOTP setup with secret display, code verification modal.

### Hooks (`useSsoMfa.ts`)

- `useSsoProviders(companyId)` – CRUD for SSO providers.
- `useMfaStatus(userId)` – Status, enable, verify, disable, validate, TOTP URI.

## Key Decisions

- **TOTP verification is a stub** — accepts "123456" or SHA-256-based time codes during MVP. Real TOTP algorithm (RFC 6238) requires a TOTP library in production.
- **SSO resolve** is based on email domain matching (`domain_hint` column). Real SAML/OIDC redirect flow deferred.
- **Backup codes** are 8× `XXXX-XXXX` format, stored as comma-separated strings.
- **MFA lockout** — 5 failed attempts → 15-minute lock. `locked_until` timestamp checked on each validate.
- **No real IdP integration** — this is configuration + validation stubs. Production requires Spring Security SAML/OIDC libraries.
- Entities live in `auth-service`.
