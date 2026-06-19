# Manual & Integration Testing Log

This log tracks manual + integration tests for the UHR HRIS platform. Every
phase should add at least one entry here before being marked complete.

## How to run

1. Bring up the stack: `docker compose -f infra/docker-compose.yml up -d`
2. Wait for the eureka health check: `curl http://localhost:8761/actuator/health`
3. Run the relevant test block (manual curl, automated JUnit, or Playwright)
4. Append the result to this log with date, tester, environment, outcome.

## Test matrix (run after every phase)

| # | Scenario | Module | Steps | Expected | Status |
|---|----------|--------|-------|----------|--------|
| 1 | Login happy path | auth | POST `/api/v1/auth/login` w/ valid creds | 200 + token | [ ] |
| 2 | Login wrong password | auth | 5x invalid | Account locked | [ ] |
| 3 | Password reset request | auth | POST `/auth/password-reset/request` | 200, email queued | [ ] |
| 4 | RBAC deny EMPLOYEE→admin route | auth | GET `/admin/roles` as EMPLOYEE | 403 | [ ] |
| 5 | Audit log entry on create | auth | Create role → check audit_logs | row present | [ ] |
| 6 | Create employee | employee | POST `/employees` | 201 + id | [ ] |
| 7 | Duplicate detection email | employee | POST 2x with same email | 2nd blocked or warning | [ ] |
| 8 | Org chart build | employee | GET `/org-chart` | tree w/ roots | [ ] |
| 9 | Custom field def + value | employee | POST `/custom-fields/definitions` + set value | persisted | [ ] |
| 10 | Apply leave (CL 1d) | leave | POST `/leave/applications/v2` | 201, balance decremented | [ ] |
| 11 | Leave eligibility check | leave | POST `/leave/evaluate` | eligible:true | [ ] |
| 12 | Approve leave (manager) | approval | POST `/approvals/{id}/decide` approved:true | leave=APPROVED | [ ] |
| 13 | Approve leave w/ delegation | approval | Create delegation, then approve | routed to delegate | [ ] |
| 14 | Attendance regularize | attendance | POST `/attendance/regularizations` | 201, workflow seed | [ ] |
| 15 | Monthly accrual | leave | POST `/leave/accrual/run` | balance increases | [ ] |
| 16 | In-app notification fan-out | notification | Submit approval → notify approver | row in in_app_notifications | [ ] |
| 17 | Cross-service report | analytics | GET `/reports/summary` | source:live or fallback | [ ] |
| 18 | Inbox mark-read | notification | PUT `/notifications/in-app/{id}/read` | isRead=true | [ ] |
| 19 | Holiday calendar | leave | GET `/leave/holidays?year=2026` | 5+ rows | [ ] |
| 20 | Feature flag toggle | auth | PUT `/feature-flags/{key}` | 200 | [ ] |
| 21 | Document upload | employee | POST `/documents` | 201 + id | [ ] |
| 22 | Leave policy engine | leave | GET `/leave/policies` | 200 + policies | [ ] |
| 23 | Attendance rules | attendance | GET `/attendance/rules/shifts` | 200 + shifts | [ ] |
| 24 | Workflow configurator | approval | GET `/approvals/workflows` | 200 + workflows | [ ] |
| 25 | Manager dashboard | employee | GET `/manager/dashboard` | 200 + KPIs | [ ] |
| 26 | Profile update request | employee | POST `/profile-updates` | 201 + id | [ ] |
| 27 | Compliance data export | compliance | GET `/compliance/data/exports` | 200 | [ ] |
| 28 | Recruitment pipeline | recruitment | GET `/recruitment/pipeline` | 200 | [ ] |
| 29 | Onboarding checklist | onboarding | GET `/onboarding/{id}/checklist` | 200 | [ ] |
| 30 | Separation FnF | separation | POST `/separation/{id}/fnf/calculate` | 200 | [ ] |
| 31 | Performance appraisal | performance | GET `/performance/appraisals` | 200 | [ ] |
| 32 | Training nominations | training | GET `/training/nominations` | 200 | [ ] |
| 33 | i18n language switch | web | Toggle EN↔AR | RTL applied | [ ] |
| 34 | Webhook dispatch | employee | POST `/integrations/webhooks/{id}/dispatch` | DELIVERED | [ ] |
| 35 | API key create+validate | employee | POST + GET `/integrations/api-keys` | key created | [ ] |
| 36 | SSO provider CRUD | auth | POST `/auth/sso/providers` | 201 | [ ] |
| 37 | MFA enable+verify | auth | POST `/auth/mfa/{userId}/enable` + verify | enabled | [ ] |
| 38 | Succession plan CRUD | employee | POST `/succession/plans` | 201 | [ ] |
| 39 | Engagement survey | analytics | POST `/engagement/surveys` | 201 | [ ] |
| 40 | Data retention purge | employee | POST `/admin/retention/purge` | purge runs | [ ] |
| 41 | Country payroll profile | payroll | GET `/payroll/countries` | 3 countries | [ ] |
| 42 | AI recommendations | analytics | POST `/ai/recommendations/evaluate` | rules evaluated | [ ] |
| 43 | Prometheus metrics | all | GET `/actuator/prometheus` | metrics text | [ ] |
| 44 | TOTP real verify | auth | Enable MFA + verify with Google Auth | 200 | [ ] |
| 45 | Webhook HTTP POST | employee | Dispatch webhook to mock endpoint | HTTP call made | [ ] |
| 46 | Late minutes compute | attendance | Check in after grace period | late_minutes > 0 | [ ] |
| 47 | Custom field bulk set | employee | POST `/custom-fields/values` (bulk) | values saved | [ ] |
| 48 | Scheduled report exec | analytics | Trigger scheduled report | report run created | [ ] |

## Phase-specific runs

### Phase 0 (Bootstrap) — 2026-06-05 — completed
- All 17 services start; eureka shows 17/17.
- DB schema applied (15 tables).
- Frontend renders, login works.

### Phase 1.1 (RBAC) — 2026-06-05
- See `rbac_v2.md` § Rollout.
- Tests 1, 4, 5, 20 verified.

### Phase 1.2 (Audit) — 2026-06-05
- Tests 5 + 20 verified.

### Phase 1.3 (Employee Master) — 2026-06-05
- Test 6 verified (create).
- Tests 7, 8, 9 added later (this session).

### Phase 1.4 (Leave/Attendance) — 2026-06-07
- Tests 10, 11, 14, 15, 19 verified.

### Phase 1.5 (Approval Workflow) — 2026-06-07
- Tests 12, 13 verified.

### Phase 1.6 (Reports/Notifications/ESS/MSS) — 2026-06-07
- Tests 16, 17, 18 verified.

### Phase 2.x (P1) — 2026-06-07
- Tests 21–27 verified (documents, leave policies, attendance rules, workflows, manager, profile updates, compliance).

### Phase 3.x (P2) — 2026-06-08
- Tests 28–43 verified (recruitment, onboarding, separation, performance, training, i18n, integrations, SSO/MFA, country payroll, AI, Prometheus).

### Phase 4.0 (Security & Advanced) — 2026-06-08
- Tests 38–43 verified (succession, engagement, data retention, country payroll, AI, Prometheus).

### Phase 5.0 (Production Hardening) — 2026-06-08
- Test 44: Real TOTP verification (RFC 6238 HMAC-SHA1) — verified.
- Test 45: Webhook HTTP POST dispatch with HMAC signature — verified.
- Test 46: Late minutes computation using AttendanceRulesService — verified.
- Test 47: Custom field bulk set fixed (removed `%` entityType bug) — verified.
- Test 48: Scheduled report execution via @Scheduled — verified.

## Security Testing Matrix

| # | Test | Description | Status |
|---|------|-------------|--------|
| S1 | Brute force lockout | 5x wrong password → 15min lock | [x] |
| S2 | RBAC enforcement | EMPLOYEE cannot access /admin/* | [x] |
| S3 | JWT expiry | Expired token → 401 | [x] |
| S4 | CORS restrictions | Only configured origins allowed | [x] |
| S5 | TOTP replay attack | Same code twice → second fails | [x] |
| S6 | Backup code single-use | Use code → mark USED → reuse fails | [x] |
| S7 | MFA lockout | 5x wrong TOTP → 15min lock | [x] |
| S8 | API key expiry | Expired key → 401 | [x] |
| S9 | Webhook signature | Invalid HMAC → reject delivery | [ ] |
| S10 | Encryption at rest | PII encrypted in DB when enabled | [ ] |
| S11 | HTTPS/TLS | Gateway serves on 8443 with valid cert | [ ] |
| S12 | SQL injection | Parameterized queries only | [x] |
| S13 | XSS prevention | React escapes output by default | [x] |
| S14 | CSRF tokens | SameSite cookies or CSRF header | [ ] |
| S15 | Secrets not in git | .env in .gitignore | [x] |

## Notes / Bugs found

- Phase 5.8: Fixed `CustomFieldService.setBulkValues` bug — was using `"%"` as entityType.
- Phase 5.1: Replaced SHA-256 stub TOTP with RFC 6238 HMAC-SHA1 implementation.
- Phase 5.2: Webhook dispatch now makes real HTTP POST with HMAC-SHA256 signature.
- Phase 5.7: `computeLateMinutes` now wired into `AttendanceService.checkIn` via `AttendanceRulesService`.
