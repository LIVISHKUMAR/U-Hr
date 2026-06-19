# Phase 4: Security, Monitoring & Advanced Features

## Overview

Phase 4 adds production hardening: TLS/HTTPS, encryption at rest for PII, Prometheus monitoring, data retention automation, succession planning, engagement surveys, multi-country payroll, and AI recommendations.

## 4.1 HTTPS/TLS

### Self-Signed Certificates

```bash
# Generate certificates
bash scripts/generate-certs.sh

# Run with TLS
docker compose -f docker-compose.yml -f docker-compose.tls.yml up
```

Gateway listens on `https://localhost:8443` when `SSL_ENABLED=true`.

### Files
- `scripts/generate-certs.sh` — Generates CA + server certs + PKCS12 keystore
- `docker-compose.tls.yml` — TLS override for Docker Compose
- `certs/` — Generated certificates (not committed to git)

## 4.2 Encryption at Rest

### Migration: `V3_1__encryption_at_rest.sql`

Adds encrypted columns for PII fields using pgcrypto:
- `ssn_encrypted`, `passport_number_encrypted`, `national_id_encrypted`
- `personal_email_encrypted`, `mobile_encrypted`
- `date_of_birth_encrypted`, `blood_group_encrypted`, `marital_status_encrypted`

Plus `encryption_keys` and `encryption_audit_log` tables.

### Feature Flags
- `feature.security.encryption` — Enable encryption/decryption in the application layer
- `feature.security.encryption.audit` — Log all crypto operations

### Usage
```java
@Autowired
private EncryptionService encryptionService;

// Encrypt
byte[] encrypted = encryptionService.encrypt("sensitive-data");

// Decrypt
String decrypted = encryptionService.decrypt(encrypted);
```

## 4.3 Secrets Management

### Environment-Based (Development)

Copy `.env.example` to `.env` and configure:
```bash
cp .env.example .env
# Edit .env with your values
```

### Vault Stub (Production)

For production, replace the stub with HashiCorp Vault or cloud KMS.

## 4.4 Prometheus Monitoring

### Setup

```bash
docker compose -f docker-compose.yml -f docker-compose.monitoring.yml up
```

- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin123)

### Actuator Endpoints

Every service exposes:
- `/actuator/health` — Health check
- `/actuator/prometheus` — Prometheus metrics
- `/actuator/metrics` — Micrometer metrics

### Files
- `docker-compose.monitoring.yml` — Prometheus + Grafana services
- `config/prometheus.yml` — Scrape configuration for all 15 services

## 4.5 Data Retention

### Migration: `V3_5__data_retention.sql`

Tables: `data_retention_policies`, `data_retention_archive_log`

### Default Policies
| Table | Retention Days | Archive |
|-------|---------------|---------|
| audit_logs | 730 | Yes |
| login_attempts | 365 | No |
| in_app_notifications | 90 | No |
| survey_responses | 1095 | Yes |
| report_runs | 365 | No |
| approval_history | 1095 | Yes |

### Feature Flags
- `feature.retention.purge` — Enable automated purge
- `feature.retention.archive` — Enable archiving before purge

### API
- `GET /api/v1/admin/retention/policies`
- `POST /api/v1/admin/retention/policies`
- `POST /api/v1/admin/retention/purge` — Manual trigger

## 4.6 Succession Planning

### Migration: `V3_2__succession_planning.sql`

Tables: `succession_plans`, `succession_candidates`, `succession_review_history`

### Feature Flags
- `feature.succession.core` — Enable module
- `feature.succession.readiness` — Enable readiness scoring

### API
- `GET/POST/PUT/DELETE /api/v1/succession/plans`
- `GET/POST/PUT/DELETE /api/v1/succession/plans/{id}/candidates`
- `GET/POST /api/v1/succession/plans/{id}/reviews`

## 4.7 Engagement Surveys

### Migration: `V3_3__engagement_surveys.sql`

Tables: `engagement_surveys`, `survey_questions`, `survey_responses`, `survey_answers`

### Feature Flags
- `feature.engagement.surveys` — Enable surveys
- `feature.engagement.pulse` — Enable pulse (quick) surveys

### API
- `GET/POST/PUT/DELETE /api/v1/engagement/surveys`
- `POST /api/v1/engagement/surveys/{id}/activate`
- `POST /api/v1/engagement/surveys/{id}/close`
- `GET /api/v1/engagement/surveys/{id}/results`

## 4.8 Multi-Country Payroll

### Migration: `V3_4__multi_country_payroll.sql`

Tables: `country_payroll_profiles`, `country_tax_rules`, `country_social_contributions`, `country_public_holidays`

### Seeded Countries
- UAE (AED)
- USA (USD)
- India (INR)

### Feature Flags
- `feature.payroll.multi_country` — Enable multi-country config
- `feature.payroll.tax_engine` — Enable automated tax calculation

### API
- `GET/POST/PUT /api/v1/payroll/countries`
- `GET/POST /api/v1/payroll/countries/{code}/tax-rules`
- `GET/POST /api/v1/payroll/countries/{code}/contributions`
- `GET/POST /api/v1/payroll/countries/{code}/holidays`

## 4.9 AI Recommendations

### Migration: `V3_6__ai_recommendations.sql`

Tables: `ai_recommendation_rules`, `ai_recommendation_logs`

### Seeded Rules
1. High Absence Alert (Priority 1)
2. Performance Decline (Priority 2)
3. Flight Risk (Priority 1)
4. Training Overdue (Priority 3)
5. Succession Gap (Priority 2)

### Feature Flags
- `feature.ai.recommendations` — Enable engine
- `feature.ai.insights` — Enable workforce insights

### API
- `GET/POST/PUT/DELETE /api/v1/ai/recommendations/rules`
- `POST /api/v1/ai/recommendations/evaluate`
- `GET /api/v1/ai/recommendations`
- `POST /api/v1/ai/recommendations/{id}/acknowledge`
- `POST /api/v1/ai/recommendations/{id}/dismiss`
