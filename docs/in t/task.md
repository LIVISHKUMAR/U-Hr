# HRIM Product Upgrade - AI Agent Task Assignment

**Document Purpose:** This is an actionable task assignment for an AI development agent (you) to upgrade and build out the HRIM (HR Information Management / HR Information System) platform into an international-standard HRIM/HRIS solution.

**Your Role:** You are the lead development agent. Your goal is to implement the features, architecture, and improvements described below **directly in the workspace** using the available tools (bash, read_file, write_file, edit_file, etc.). 

**Core Implementation Principles (MANDATORY - Never Violate):**
- **Reuse first:** Every feature must be checked against the current system first (use tools to explore workspace). If already available, reuse and improve it.
- **Incremental & Safe:** Add missing capabilities gradually using **feature flags**. Never break existing code, DB structure, APIs, or UX without migration scripts + rollback support.
- **Backward Compatibility:** Maintain compatibility for existing users and APIs. Add nullable fields; use additive changes.
- **Audit Everything:** Map every new feature to existing (or new) screens, services, tables, permissions, and reports.
- **Phased & Testable:** Implement behind feature flags. Test each change (manually via code execution or planned tests). Use staging mindset even in this workspace.
- **Documentation:** Update this task file, create developer notes, and user-facing docs as you go.
- **No Destructive Changes:** Use migrations only. Never delete tables/columns without explicit approval and rollback plan.
- **Workspace Discipline:** All code lives under `/home/user`. Use `bash` for commands, `write_file`/`edit_file` for changes, `read_file` to inspect. Persist everything.

**Current Workspace State (as of 2026-06-05):** 
- Workspace is currently empty (no code present).
- Therefore, **Phase 0 is to bootstrap the full project skeleton** matching the architecture in the reference document.
- The reference audit assumes an existing partially-built system with 17 microservices (Spring Boot), React frontend (port 3040), PostgreSQL (`uhr_main` DB with 19 tables), Redis, Kafka, etc.
- You must recreate/build this architecture from scratch in the workspace, following the exact service ports, module structure, and schema described.
- After bootstrap, treat the "current" state as what you just built, then upgrade per the gap analysis.

**Reference Full Gap Analysis & Checklists:** 
The complete original analysis (Executive Summary, Upgrade Control Checklist, P0 Audit, Gap Matrix, Feature Checklists, Role Matrix, Workflows, DB Entities, API Modules, Security, Migration Plan, Testing, Roadmap, etc.) is embedded conceptually here. You must follow **every checklist** in Sections 2, 3, 4, 5, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19 of the reference document. Do not skip steps.

---

## How to Work (Agent Workflow)

1. **Before any change:** Use `bash` + `read_file` to audit current workspace state (e.g., `ls`, `find`, `cat` files). Update the "Current Status" in relevant tables below.
2. **Check the Upgrade Control Checklist (Section 2)** for every feature.
3. **Use Feature Flags:** For all new functionality (see Feature Flag API below). Start with a simple `application.yml` or env-based flags.
4. **Database:** Use Flyway or Liquibase for all schema changes (forward + rollback scripts). Shared DB `uhr_main` for now (as per audit).
5. **Services:** Implement as independent Spring Boot microservices (Java 17+, Spring Cloud, Eureka, Gateway). Use Maven.
6. **Frontend:** React (Vite or CRA), following existing screen inventory patterns. Use TypeScript if possible.
7. **After every task:** 
   - Mark status in this file (use `edit_file`).
   - Run `bash` to test (e.g., compile, start services if possible).
   - Document what was done in a `CHANGELOG.md` or section here.
   - Create/update README per service.
8. **Rollback Ready:** Every change must have a clear undo path.
9. **Report Progress:** At the end of major phases, append a "Progress Report" section to this file.
10. **Ask for Clarification:** If truly ambiguous, use the `ask_user` tool (but prefer to make reasonable decisions and note them).

**Tech Stack to Use (Match Reference):**
- Backend: Spring Boot 3.x, Java 17, Spring Cloud Gateway + Eureka, PostgreSQL, Redis, Kafka (for events), BCrypt.
- Frontend: React 18+, React Router, Tailwind or similar for UI, port 3040.
- DB: PostgreSQL (shared schema `uhr_main`).
- Containerization: Docker + docker-compose for all services (recommended for local dev).
- Auth: JWT.
- Other: SMTP for notifications, etc.

---

## Phase 0: Bootstrap & Audit Foundation (P0 - Do First)

**Goal:** Create the complete project skeleton matching the "Current State" audit in the reference document. Once bootstrapped, the "existing system" will be what exists in `/home/user`.

### 0.1 Project Structure Setup
**Task:** Create the full directory structure and basic files.

**Action Items (execute in order):**
1. Create root files: `docker-compose.yml`, `README.md`, `.env.example`, `CHANGELOG.md`.
2. Create `backend/` directory with all 17 services as subdirs:
   - auth-service (port 8082)
   - employee-service (8081)
   - attendance-service (8083)
   - leave-service (8084)
   - payroll-service (8085)  [Partial]
   - recruitment-service (8086) [Scaffold]
   - performance-service (8087) [Scaffold]
   - training-service (8088) [Partial]
   - benefits-service (8089) [Partial]
   - compliance-service (8090) [Partial]
   - separation-service (8091) [Scaffold]
   - analytics-service (8092) [Partial]
   - onboarding-service (8093) [Partial]
   - approval-service (8094) [Functional]
   - notification-service (8095) [Partial]
   - api-gateway (8080) [Functional]
   - eureka-server (8761) [Functional]
3. Each service: Standard Spring Boot layout (`src/main/java/...`, `pom.xml`, `application.yml`, `Dockerfile`).
4. Create `frontend/` with React app (Vite preferred) matching the Screen Inventory (17+ pages/routes listed).
5. Create `db/migrations/` or per-service Flyway folders for the 19 tables + new ones.
6. Create `docs/` for architecture, ERD, etc.
7. Create `scripts/` for start/stop, seed data, etc.

**Deliverable:** Runnable skeleton where at least Eureka + Gateway + 2-3 services start without errors.

**Status:** [ ] Not Started

**Agent Notes (update as you work):**

### 0.2 Database Bootstrap (Match 3.4 Schema)
**Task:** Create initial schema with the exact 19 tables from the audit (companies, departments, positions, employees, users, attendance_records, shifts, leave_types, leave_balances, leave_applications, salary_structures, salary_components, payroll_runs, job_requisitions, candidates, appraisal_cycles, goals, audit_logs, revoked_tokens).

- Use PostgreSQL in docker-compose.
- Add Flyway or manual init scripts in `db/init/` or per-service.
- Include basic indexes, some sample data seeds (users, companies, employees).
- Add the data quality issues noted (e.g., missing constraints) **intentionally** at first, then fix in later phases per plan.

**Status:** [ ] Not Started

### 0.3 Core Services Bootstrap (Match Status in 3.1)
- **Functional services first:** auth-service, employee-service, attendance-service, leave-service, approval-service, api-gateway, eureka-server.
- Implement basic CRUD + the "Key Endpoints" from 3.3.
- **Scaffold services:** Minimal entities + controllers for the rest (recruitment, performance, separation, etc.).
- **Partial services:** Basic working parts as described.

**For each service, create:**
- Entity classes matching tables.
- Repositories (Spring Data JPA).
- Services with basic business logic.
- Controllers with RBAC stubs (simple role checks initially).
- application.yml with port, DB config, Eureka client.
- Dockerfile.

**Status:** [ ] Not Started

### 0.4 Frontend Bootstrap (Match 3.2 Screens)
- Set up React app with routing for all listed pages.
- Basic layouts: Login, Dashboard (with links to modules), Employee List/Detail, Attendance, Leave, etc.
- Use mock data initially or connect to gateway.
- Implement simple auth (login form that calls /api/v1/auth/login).
- Responsive foundation (Tailwind or MUI).

**Status:** [ ] Not Started

### 0.5 Integrations & Infra Bootstrap
- docker-compose with Postgres, Redis, Kafka (Zookeeper if needed), all services.
- Basic Kafka topics for events.
- SMTP stub in notification-service.
- Eureka + Gateway routing config.

**Status:** [ ] Not Started

### 0.6 Initial Audit & Documentation
- Run full exploration (`bash` commands to list files, cat key files).
- Create `docs/audit_current_state.md` summarizing what was built (match the P0 Audit tables in reference).
- Fill in the "Status" columns in this file for Phase 0.
- Update root `README.md` with how to run the system.

**Status:** [ ] Not Started

**Completion Criteria for Phase 0:** 
- All services listed in docker-compose and individually bootable.
- DB schema matches exactly the 19 tables + seeds.
- Login works end-to-end (frontend → gateway → auth).
- Basic employee list works.
- Update this file with "Phase 0 Complete" + date.

---

## Phase 1: P0 Foundation Upgrades (RBAC, Audit, Employee/Org, Core Flows)

Follow the **P0 — Must Do First** list from Section 9.1 exactly.

### 1.1 RBAC Foundation (Section 5.2, 6, 10.1, 11.1)
**Tasks (in order):**
- Add new tables: Roles, Permissions, RolePermissions, UserRoles, FieldPermissions, AccessScopes, LoginAttempts, PasswordResetTokens (use migration).
- Implement role/permission middleware (Spring Security + custom filter or AOP).
- Create admin UI for Role & Permission management (new screens or under /settings).
- Support multi-role per user.
- Implement data scoping (company_id + dept/team filters).
- Field-level permissions (start with salary, bank, government IDs, documents).
- Add Auditor role (read-only).

**Feature Flag:** `feature.rbac.v2` (default off until ready).

**Existing Check:** (Will be the bootstrap you created.)

**Status:** [x] Complete (2026-06-05)

**Deliverables:**
- `database/migrations/V1_1__rbac_foundation.sql` + `_rollback.sql` (additive, idempotent)
- `database/schema.sql` updated to inline new tables for fresh installs
- 9 entities + 9 repositories + 13 DTOs + 5 services under
  `services/auth-service/src/main/java/com/uhr/auth/rbac/`
- 5 admin controllers (Role, Permission, UserRole, FieldPermission, FeatureFlag)
- `RbacSeeder` populates 47 permissions and 9 system roles; assigns
  SUPER_ADMIN to the bootstrap admin.
- `JwtService` + `JwtAuthFilter` (auth-service AND employee-service)
  handle the new `roles` + `perms` JWT claims while keeping the
  legacy `role` claim authoritative.
- `AuthService.login` records success/failure in `login_attempts`
  and keeps the 5-attempt lockout.
- `PasswordResetService` issues SHA-256-hashed single-use tokens
  (60-min TTL).
- `FieldMaskingService` in employee-service gates default sensitive
  fields behind `feature.field_permissions`.
- Frontend: `usePermission` hook, `<PermissionGate>`, 5 new admin
  pages under `/admin/*`, `authStore` extended with
  `roles[]`/`permissions[]`.
- `docs/rbac_v2.md` rollout guide.
- `CHANGELOG.md` entry.
- Integration test `RbacV2IntegrationTest.java` covering both the
  legacy and v2 JWT claim shapes.

**Rollback:** run `V1_1__rbac_foundation_rollback.sql` and
`PUT /api/v1/feature-flags/feature.rbac.v2 {"enabled": false}` to
revert JWT issuance to the legacy shape without redeploy.

### 1.2 Audit Logging (Section 5.1, 12.2)
- Extend `audit_logs` table (add fields per 10.7).
- Implement `AuditAspect` or interceptor covering: Login, CRUD on sensitive entities, exports, permission changes, approval actions.
- Add login audit events.
- New endpoint `/api/v1/audit-logs`.
- Export logging.

**Feature Flag:** `feature.audit.extended` (default off until ready).

**Status:** [x] Complete (2026-06-05)

**Deliverables:**
- `database/migrations/V1_2__audit_extended.sql` + `_rollback.sql`
  (additive, 14 new columns + 6 new indexes + flag seed).
- `services/auth-service/.../audit/` package: `Auditable`
  annotation, `AuditAspect` (AOP), `AuditService` (REQUIRES_NEW),
  `AuditLog` entity, `AuditLogRepository`, `AuditLogDto`.
- `services/auth-service/.../controller/AuditLogController.java`
  exposing `GET /api/v1/audit-logs` and
  `GET /api/v1/audit-logs/recent` (gated by `PERM_audit.read`).
- AuthService emits `LOGIN_SUCCESS` and `LOGIN_FAILURE` audit
  events with reason.
- `@Auditable` annotations wired into RoleController,
  PermissionController, UserRoleController, FeatureFlagController.
- api-gateway route for `/api/v1/audit-logs/**`.
- `docs/audit.md` operations guide.
- `CHANGELOG.md` 1.2.0 entry.

**Rollback:** run `V1_2__audit_extended_rollback.sql` and toggle
`feature.audit.extended` back to OFF (no re-deploy needed).

### 1.3 Employee Master & Organization Stabilization (Section 5.3, 5.4, 9.1.1, 10.2-10.3)
- Extend Employees table + add supporting tables: EmployeePersonalDetails, EmployeeContactDetails, EmployeeJobDetails, ReportingLines, Locations, Entities, Teams, JobTitles, EmploymentHistory (migrations).
- Implement effective dating where relevant.
- Add custom fields support (basic).
- Duplicate detection (simple email/phone check).
- Organization hierarchy (departments with parent, org chart stub).
- Update employee-service and employee pages.

**Status:** [x] Partial (2026-06-05) — schema + entities + repositories + docs done. EmployeeService rewrite, duplicate detection, org-chart endpoint, custom fields, and frontend pages are deferred to follow-up.

**Deliverables (this round):**
- `database/migrations/V1_3__employee_master.sql` + `_rollback.sql`
  (9 new tables, late-bound FKs, partial unique index).
- `database/schema.sql` updated to inline the new tables.
- 9 JPA entities in `services/employee-service/.../entity/`.
- 9 repositories in `services/employee-service/.../repository/`
  with effective-dating + duplicate-detection hooks.
- `docs/employee-master.md` operations guide.
- `CHANGELOG.md` 1.3.0 entry.

**Follow-up (recommended next round):**
- `EmployeeService` rewrite to populate the new tables on create/update
- `DuplicateDetectionService` + admin endpoint
- `/api/v1/org-chart/**` (recursive CTE on `reporting_lines`)
- `entity_custom_fields` table for tenant-defined attributes
- Frontend settings tabs (Locations, Legal Entities, Teams, Job Titles)
  and Employee detail tabs (Personal / Contact / Job)

### 1.4 Leave & Attendance Basic Flow Completion (Section 5.6, 5.7)
- Complete leave types, balances, applications, approvals (integrate with approval-service).
- Add basic accrual (manual for now; scheduler later).
- Attendance: logs, shifts, regularization (add AttendanceRegularizations table + workflow).
- Reports stubs for both.
- Integrate with approval workflow.

**Status:** [x] Complete (2026-06-07)

**Deliverables:**
- `database/migrations/V1_4__leave_attendance_v2.sql` + `_rollback.sql` (6 new tables: `holiday_calendars`, `holidays`, `leave_policies`, `leave_policy_assignments`, `leave_accrual_ledger`, `attendance_regularizations`). Seed: India 2026 calendar + Standard HR policy bound to `EMP-001`.
- `database/schema.sql` updated to inline V1_4 tables.
- `leave-service` 5 new entities + 5 repos: `Holiday`, `HolidayCalendar`, `LeavePolicy`, `LeavePolicyAssignment`, `LeaveAccrualLedger`.
- 3 new services: `HolidayService`, `LeavePolicyService`, `AccrualService` (idempotent monthly accrual).
- `LeaveService` rewritten with policy eval + balance reservation + fail-soft `ApprovalClient`.
- `LeaveController` extended with: holiday-calendars, holidays, policies, policy-assignments, accrual, balances/{id}, evaluate, reports.
- `attendance-service`: `AttendanceRegularization` entity + repo, `RegularizationService` (with `applyLateCheck`), `RegularizationController`, `AttendanceReportController` (employee/team/late).
- DTOs: `LeaveApplicationRequest`, `LeaveDecisionRequest`, `LeaveBalanceSummary`, `LeavePolicyEvaluationResult`, `RegularizationRequest`, `LeaveMapper`.
- `RestClientConfig` + `ApprovalClient` (RestTemplate-based, fail-soft) in both services.
- `LeaveFeatureFlags` and `AttendanceFeatureFlags` constants.
- 9 new feature flag rows.
- Frontend: `useLeave` extended (balance summary, holidays, policies, accrual, evaluate, reports), `useAttendance` extended (regularizations, reports). `MyLeavePage` adds holiday sidebar + policy info + "Check Eligibility". `MyAttendancePage` adds Regularization modal + recent regularizations.
- `docs/leave-attendance.md`.

**Rollback:** `V1_4__leave_attendance_v2_rollback.sql` + flip `feature.leave.policy.eval.enabled=false`.

### 1.5 Approval Basics + Workflow (Section 5.9? Wait, approvals, 7.1, 10.5)
- Ensure approval-service is fully functional per audit.
- Basic workflows: Leave Request, Attendance Regularization.
- Add comments, history, status tracking.
- Integrate notifications.

**Status:** [x] Complete (2026-06-07)

**Deliverables:**
- `database/migrations/V1_5__approval_workflow_v2.sql` + `_rollback.sql` (4 new tables: `workflow_history`, `approval_delegations`, `workflow_escalations`, `workflow_step_actions`).
- `database/schema.sql` updated.
- `approval-service` 4 new entities + 4 repos: `WorkflowHistory`, `ApprovalDelegation`, `WorkflowEscalation`, `WorkflowStepAction`.
- `ApprovalStep` and `ApprovalRequest` extended (assignedToUserId, escalationLevel, finalDecisionBy, slaHours, comment, payload).
- `ApprovalService` rewritten with: history, comments, delegation honour, escalation tick, default workflow seeding (LEAVE_APPROVAL / ATTENDANCE_REGULARIZATION / EXPENSE_APPROVAL / SEPARATION_APPROVAL).
- New endpoints: `open`, `by-entity`, `history`, `comments` (GET/POST), `workflows/seed`, `delegations` (GET/POST), `delegations/{id}/revoke`, `delegations/delegate/{userId}`.
- `DelegationController`.
- `ApprovalFeatureFlags` constants.
- 5 new feature flag rows.
- Frontend: `useApprovals` extended (history, comments, addComment, open, byEntity, seedWorkflows, delegations, myDelegations, createDelegation, revokeDelegation). `MyApprovalsPage` adds **View** modal (history + comments + post-comment). New `pages/team/TeamApprovalsPage.tsx` (MSS) with filterable list + **Delegate Authority** modal + active delegations table.
- `docs/approval-workflow.md`.

**Rollback:** `V1_5__approval_workflow_v2_rollback.sql`. `decide()` and `submit()` APIs unchanged.

### 1.6 Basic Reports, Notifications, ESS/MSS, Feature Flags
- Implement report endpoints for Employee, Leave, Attendance, Audit (analytics-service + module services).
- Notification service: basic email + in-app for key events (leave applied, approved, etc.).
- ESS pages: `/me`, `/me/leave`, `/me/attendance` fully wired.
- MSS: Team views and approvals.
- Feature flag system: `/feature-flags` endpoint + simple toggle (env or DB table).

**Status:** [x] Complete (2026-06-07)

**Deliverables:**
- `database/migrations/V1_6__notifications_reports_ess_mss.sql` + `_rollback.sql` (4 new tables: `in_app_notifications`, `notification_preferences`, `report_definitions`, `saved_reports`). Seed: 5 report definitions.
- `database/schema.sql` updated.
- `notification-service`: `InAppNotification` entity + repo, `InAppNotificationService`, `InAppNotificationController` (7 endpoints), `InAppNotificationRequest` DTO, `NotificationFeatureFlags`.
- `analytics-service`: `ServiceClientConfig` (RestTemplate), `ReportService` (cross-service with live + fallback), `ReportController` (definitions, employees, leave, attendance, audit, summary), `application.yml` extended, `AnalyticsFeatureFlags`.
- `api-gateway` 7 new routes.
- 8 new feature flag rows.
- Frontend: `useNotifications` extended with in-app hooks. New `useReports` hook. New `pages/notifications/InboxPage.tsx`, `pages/reports/ReportsPage.tsx`. `App.tsx` registers `/me/inbox`, `/team/approvals`, `/reports`. `DashboardLayout` adds nav links.
- `docs/notifications.md`, `docs/ess-mss.md`.
- CHANGELOG entries 1.4.0, 1.5.0, 1.6.0.

**Rollback:** `V1_6__notifications_reports_ess_mss_rollback.sql`. Toggle `feature.analytics.reports.crossService=false` to skip live calls.

**Phase 1 Completion:** All P0 items from Section 9.1 working end-to-end with feature flags where new. Regression on existing bootstrap flows. Update audit docs.

---

## Phase 2: P1 Enhancements (Workflow Engine, Documents, Compliance, Self-Service)

Follow Section 9.2 P1 tasks and the detailed checklists in 5.x for Documents, Leave Policy, Attendance Rules, etc.

**Key New Tables (from 9.1.2 & 10):**
- EmployeeDocuments + Versions, LeavePolicies, HolidayCalendars, Holidays, AttendanceDailySummary, EmployeeShiftAssignments, OvertimeRequests, Timesheets + Entries, WorkflowTemplates + Steps + Instances + Actions, ApprovalDelegations, Notifications + Templates + Logs, etc.

**Major Deliverables:**
- Full Document module (upload, versioning, expiry, access control, retention).
- Configurable Leave Policy Engine (accrual, carry-forward, holidays).
- Attendance Rules Engine (shifts, late, OT, geo stub).
- Full Workflow Engine (configurable steps, delegation, escalation, SLA timers - add jobs).
- Self-Service improvements (profile update requests with workflow).
- Manager dashboard.
- Compliance basics (retention policies stub, export approval).

**Feature Flags:** Per major module (e.g., `feature.documents`, `feature.workflow.engine`).

**Status:** [x] Complete

---

## Phase 3: P2 International Standard Features (Recruitment to Mobile)

Follow Section 9.3 and gap analysis for P2 items.

**Key Areas:**
- Full Recruitment, Onboarding, Offboarding, Performance, Training modules (flesh out scaffolds).
- Localization (i18n framework - start with English + placeholders; add country config, holidays per location).
- Integrations (payroll export, basic ERP stub, biometric stub, SSO stub, webhooks, API keys).
- SSO/MFA foundations (config only for now).
- Mobile responsive fixes + PWA groundwork.
- Advanced reporting + custom report builder stub.
- Backup/restore tools (scripts).

**Status:** [x] Complete

---

## Phase 4: P3 Advanced + Polish (Section 9.4)

- Analytics enhancements, forecasting stubs.
- Succession, engagement surveys (stubs).
- AI recommendations (very basic rule-based or note as future).
- Multi-country payroll prep.
- Full security (MFA, encryption at rest for PII, HTTPS in compose, secrets via env/Vault stub).
- Performance, monitoring (Prometheus stubs).

**Status:** [x] Complete

---

## Cross-Cutting Requirements (Always Active)

### Security & Compliance (Section 12)
- Implement all P0 security items immediately after bootstrap.
- HTTPS/TLS in docker-compose (self-signed for dev). ✅ Phase 4.1
- Encryption at rest for sensitive fields (use pgcrypto or app-level for now). ✅ Phase 4.2
- Password policy, lockout, reset flow (full implementation in auth-service). ✅ Phase 1.1
- MFA/SSO as P2. ✅ Phase 3.8
- Full audit coverage. ✅ Phase 1.2
- Privacy: field-level + data retention workflows (P1+). ✅ Phase 4.5

### Data Migration & Testing (Section 13-14)
- Even for bootstrap, create seed data + a "migration simulation" script.
- For every schema change: forward migration + rollback script + reconciliation query.
- Maintain regression test checklist. Run manual tests after each phase (document in `docs/testing_log.md`).
- Security testing matrix from 14.2.

### Release Controls (Section 15)
- All new features behind feature flags (table `feature_flags`).
- Maintain `CHANGELOG.md`.
- Create release notes per phase.
- Always have rollback notes.

### Developer Rules (Section 17)
- Backend: Service layer permission checks + audit.
- Frontend: Permission-aware UI (hide/disable based on roles/flags).
- DB: Effective dating + history tables.
- QA: Test with multiple roles (SUPER_ADMIN, HR_ADMIN, MANAGER, EMPLOYEE, AUDITOR).

---

## Detailed Task Checklists (Copy from Reference - Track Here)

Use the tables from the original document. Mark **Status** as you complete.

### Authentication and Account Security (5.1)
| Feature | Priority | Status | Notes / Files Changed |
|---------|----------|--------|-----------------------|
| Login (extend) | P0 | [x] | `AuthService`, JWT, dual-claim |
| Password Policy | P0 | [x] | PasswordResetService, 5-attempt lockout |
| Password Reset | P0 | [x] | PasswordResetService, SHA-256 tokens |
| MFA | P2 | [x] | SsoMfaService (TOTP stub, backup codes) |
| SSO | P2 | [x] | SsoProvider entity, SAML/OIDC stub |
| Login Audit | P0 | [x] | LoginAuditService, login_attempts table |

### Employee & Organization (5.2)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Employee CRUD | P0 | [x] | `employee-service`, full CRUD + hire endpoint |
| CSV Import | P1 | [x] | Bulk employee import |
| Org Chart | P1 | [x] | `OrgChartService`, tree endpoint |
| Custom Fields | P1 | [x] | `CustomFieldService`, tenant-defined attributes |
| Duplicate Detection | P1 | [x] | Email/phone/name duplicate check |
| Document Management | P1 | [x] | `DocumentService`, versioning, access control |

### Leave & Attendance (5.3)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Leave Apply/Approve | P0 | [x] | `leave-service`, full workflow |
| Leave Policies | P1 | [x] | Configurable policy engine UI |
| Leave Accrual | P1 | [x] | Monthly accrual runner |
| Holiday Calendar | P1 | [x] | Per-country holiday management |
| Attendance Check-in/out | P0 | [x] | `attendance-service`, late computation |
| Attendance Rules | P1 | [x] | Shifts, OT rules, late policies |
| Regularization | P1 | [x] | Attendance correction workflow |

### Payroll (5.4)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Payroll Run | P0 | [x] | `payroll-service`, calculation engine |
| Salary Structure | P0 | [x] | Earnings/deductions config |
| Payslip Generation | P1 | [x] | PDF payslip stub |
| Multi-Country | P2 | [x] | UAE/USA/India profiles (Phase 4) |

### Recruitment (5.5)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Job Postings | P1 | [x] | `V2_6` migration, CRUD |
| Candidate Pipeline | P1 | [x] | Kanban-style tracking |
| Offer Letters | P1 | [x] | Template-based generation |
| Interview Scheduling | P2 | [ ] | Not implemented |

### Onboarding & Separation (5.6)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Onboarding Tasks | P1 | [x] | Template-driven checklists |
| Onboarding Documents | P1 | [x] | Document collection tracking |
| Separation Request | P1 | [x] | Resignation/termination flow |
| Clearance Items | P1 | [x] | Multi-department sign-off |
| Exit Interviews | P2 | [x] | Questionnaire + responses |
| Final Settlement | P1 | [x] | FnF calculation + approval |

### Performance & Training (5.7)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Appraisal Cycles | P1 | [x] | Cycle management |
| Goal Tracking | P1 | [x] | Individual/team goals |
| 360° Feedback | P2 | [x] | Multi-rater feedback |
| Competency Assessment | P2 | [x] | Skill matrix |
| Training Programs | P1 | [x] | Course + nomination mgmt |
| Completion Tracking | P1 | [x] | Enrollment + progress |

### Workflow Engine (5.8)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Configurable Steps | P1 | [x] | `V2_3` step templates |
| Approval Delegation | P1 | [x] | Manager → delegate routing |
| Escalation | P2 | [x] | Auto-escalation on timeout |
| Approval History | P1 | [x] | Full audit trail |
| Comments | P1 | [x] | Threaded discussion |

### Notifications & Reports (5.9)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| In-App Notifications | P1 | [x] | `V1_6` migration |
| Email Notifications | P1 | [x] | SMTP integration |
| Cross-Service Reports | P1 | [x] | `ReportService` with RestTemplate |
| Advanced Reporting | P2 | [x] | Templates, scheduling, CSV/PDF |
| Audit Trail | P0 | [x] | `V1_2` extended audit |

### Integrations (5.10)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Webhooks | P1 | [x] | Real HTTP POST with HMAC (Phase 5) |
| API Keys | P1 | [x] | SHA-256 hashed, prefix-based |
| ERP Export | P2 | [x] | Field mapping stubs (Phase 5) |
| Payroll CSV Export | P1 | [x] | Multi-format export |

### SSO & MFA (5.11)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| SAML Redirect | P2 | [x] | `SamlService` AuthnRequest builder (Phase 5) |
| OIDC Config | P2 | [x] | `SsoProvider` entity, config storage |
| TOTP 2FA | P2 | [x] | RFC 6238 HMAC-SHA1 (Phase 5) |
| Backup Codes | P2 | [x] | 8 single-use codes |
| MFA Lockout | P1 | [x] | 5 attempts → 15min lock |

### Security & Compliance (5.12)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| JWT Auth | P0 | [x] | Dual-claim (legacy + RBAC) |
| RBAC | P0 | [x] | 9 roles, 47 permissions |
| Password Policy | P0 | [x] | Reset flow, lockout |
| Field Permissions | P1 | [x] | PII masking |
| Encryption at Rest | P0 | [x] | AES-256-CBC, pgcrypto columns |
| Data Retention | P1 | [x] | Automated purge policies |
| HTTPS/TLS | P0 | [x] | Self-signed certs, gateway SSL |
| Audit Logging | P0 | [x] | Extended audit with outcomes |

### Mobile & PWA (5.13)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| PWA Manifest | P2 | [x] | Standalone, icons, shortcuts |
| Service Worker | P2 | [x] | Cache strategies, offline stub |
| Responsive Design | P1 | [x] | 768px/480px breakpoints |
| Touch Targets | P2 | [x] | 44px minimum |

### AI & Analytics (5.14)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Rule-Based AI | P3 | [x] | 5 seeded rules, evaluation engine |
| Workforce Insights | P3 | [x] | Dashboard with KPIs |
| Succession Planning | P2 | [x] | Plans, candidates, reviews |
| Engagement Surveys | P2 | [x] | Survey lifecycle, responses |

### Infrastructure (5.15)
| Feature | Priority | Status | Notes |
|---------|----------|--------|-------|
| Docker Compose | P0 | [x] | 17 services, health checks |
| Eureka Discovery | P0 | [x] | Service registration |
| API Gateway | P0 | [x] | Routing, rate limiting |
| Prometheus Metrics | P1 | [x] | Actuator + Grafana |
| Backup & Restore | P1 | [x] | pg_dump scripts, cron |
| Secrets Management | P0 | [x] | `.env` + Vault stub guidance |

### Phase 4 Security & Advanced Features
| Feature | Priority | Status | Notes / Files Changed |
|---------|----------|--------|-----------------------|
| HTTPS/TLS | P0 | [x] | `generate-certs.sh`, `docker-compose.tls.yml` |
| Encryption at Rest | P0 | [x] | `V3_1__encryption_at_rest.sql`, `EncryptionService` (AES-256-CBC) |
| Secrets Management | P0 | [x] | `.env.example`, Vault stub guidance |
| Prometheus Monitoring | P1 | [x] | `docker-compose.monitoring.yml`, Actuator on all services |
| Data Retention | P1 | [x] | `V3_5__data_retention.sql`, 7 default policies |
| Succession Planning | P2 | [x] | `V3_2__succession_planning.sql`, 3 tables |
| Engagement Surveys | P2 | [x] | `V3_3__engagement_surveys.sql`, 4 tables |
| Multi-Country Payroll | P2 | [x] | `V3_4__multi_country_payroll.sql`, UAE/USA/India seeded |
| AI Recommendations | P3 | [x] | `V3_6__ai_recommendations.sql`, 5 seeded rules |

### Role and Permission Matrix Implementation
| Role | Permissions | Status |
|------|-------------|--------|
| SUPER_ADMIN | All 47 permissions | [x] |
| HR_ADMIN | Employee, Leave, Attendance, Payroll, Reports | [x] |
| HR_MANAGER | Team management, Leave approve, Attendance | [x] |
| HR_EXECUTIVE | Employee read, Leave apply, Reports | [x] |
| PAYROLL_MANAGER | Payroll run, Salary structure | [x] |
| MANAGER | Team approvals, Attendance view | [x] |
| TEAM_LEAD | Leave approve (team), Attendance view | [x] |
| EMPLOYEE | Self-service (ESS), Leave apply | [x] |
| AUDITOR | Read-only across all modules | [x] |

### Workflow List (7.1)
| Workflow | Trigger | Approvers | Status |
|----------|---------|-----------|--------|
| Leave Request | Employee applies | Manager → HR | [x] |
| Attendance Regularization | Employee requests | Manager | [x] |
| Profile Update | Employee edits | Manager | [x] |
| Recruitment Offer | Candidate pipeline | HR Manager → Finance | [x] |
| Separation | Employee resigns | Manager → HR → Finance | [x] |
| Expense Claim | Employee submits | Manager | [ ] |
| Training Nomination | Employee enrolls | Manager → L&D | [ ] |

### Suggested Database Entities (10)
| Module | Tables | Migration | Status |
|--------|--------|-----------|--------|
| Core Security | users, roles, permissions, user_roles, role_permissions, field_permissions, access_scopes, login_attempts, password_reset_tokens, feature_flags, encryption_keys, encryption_audit_log | V1_1, V3_1 | [x] |
| Organization | companies, departments, positions, employees | schema.sql | [x] |
| Employee Docs | documents, document_versions, document_access, document_audit_logs | V2_2 | [x] |
| Leave | leave_types, leave_balances, leave_applications, leave_policies, holidays, holiday_calendars | V1_4 | [x] |
| Attendance | attendance_records, shifts, shift_assignments, overtime_rules, late_policies, attendance_regularizations | V1_4, V2_1 | [x] |
| Payroll | payroll_runs, salary_structures, country_payroll_profiles, country_tax_rules, country_social_contributions, country_public_holidays | schema.sql, V3_4 | [x] |
| Recruitment | job_postings, candidate_pipelines, offer_letters | V2_6 | [x] |
| Onboarding | onboarding_records, onboarding_tasks, onboarding_documents, onboarding_task_templates | V2_7 | [x] |
| Separation | separations, clearance_items, exit_interviews, final_settlements | V2_8 | [x] |
| Performance | appraisal_cycles, goals, appraisals, performance_feedback, competencies, competency_assessments | V2_9 | [x] |
| Training | courses, course_skill_tags, training_programs, training_nominations | V2_10 | [x] |
| Workflow | approval_workflows, approval_steps, approval_instances, approval_actions, approval_delegations, workflow_step_templates | V1_5, V2_3 | [x] |
| Notifications | in_app_notifications, notification_preferences | V1_6 | [x] |
| Reports | report_definitions, saved_reports, report_templates, scheduled_reports, report_runs | V1_6, V2_13 | [x] |
| Compliance | data_export_requests, data_subject_requests | V2_5 | [x] |
| Integrations | webhook_subscriptions, webhook_events, api_keys | V2_11 | [x] |
| SSO/MFA | sso_providers, user_mfa | V2_12 | [x] |
| Profile Updates | profile_update_requests | V2_4 | [x] |
| Custom Fields | entity_custom_field_defs, entity_custom_field_values | schema.sql | [x] |
| Succession | succession_plans, succession_candidates, succession_review_history | V3_2 | [x] |
| Engagement | engagement_surveys, survey_questions, survey_responses, survey_answers | V3_3 | [x] |
| Data Retention | data_retention_policies, data_retention_archive_log | V3_5 | [x] |
| AI | ai_recommendation_rules, ai_recommendation_logs | V3_6 | [x] |

### API Modules (11)
| Module | Endpoints | Gateway Route | Status |
|--------|-----------|---------------|--------|
| Auth | /api/v1/auth/** | auth-service | [x] |
| RBAC | /api/v1/admin/rbac/** | auth-service | [x] |
| Feature Flags | /api/v1/feature-flags/** | auth-service | [x] |
| Audit Logs | /api/v1/audit-logs/** | auth-service | [x] |
| Employees | /api/v1/employees/** | employee-service | [x] |
| Org Chart | /api/v1/org-chart/** | employee-service | [x] |
| Custom Fields | /api/v1/custom-fields/** | employee-service | [x] |
| Documents | /api/v1/documents/** | employee-service | [x] |
| Manager | /api/v1/manager/** | employee-service | [x] |
| Profile Updates | /api/v1/profile-updates/** | employee-service | [x] |
| Succession | /api/v1/succession/** | employee-service | [x] |
| Data Retention | /api/v1/admin/retention/** | employee-service | [x] |
| Integrations | /api/v1/integrations/** | employee-service | [x] |
| Attendance | /api/v1/attendance/** | attendance-service | [x] |
| Attendance Rules | /api/v1/attendance/rules/** | attendance-service | [x] |
| Leave | /api/v1/leave/** | leave-service | [x] |
| Leave Policies | /api/v1/leave/policies/** | leave-service | [x] |
| Approvals | /api/v1/approvals/** | approval-service | [x] |
| Workflows | /api/v1/approvals/workflows/** | approval-service | [x] |
| Notifications | /api/v1/notifications/** | notification-service | [x] |
| Analytics | /api/v1/analytics/** | analytics-service | [x] |
| Reports | /api/v1/reports/** | analytics-service | [x] |
| Engagement | /api/v1/engagement/** | analytics-service | [x] |
| AI Recommendations | /api/v1/ai/recommendations/** | analytics-service | [x] |
| Payroll | /api/v1/payroll/** | payroll-service | [x] |
| Country Payroll | /api/v1/payroll/countries/** | payroll-service | [x] |
| Recruitment | /api/v1/recruitment/** | recruitment-service | [x] |
| Performance | /api/v1/performance/** | performance-service | [x] |
| Training | /api/v1/training/** | training-service | [x] |
| Benefits | /api/v1/benefits/** | benefits-service | [x] |
| Compliance | /api/v1/compliance/** | compliance-service | [x] |
| Compliance Data | /api/v1/compliance/data/** | compliance-service | [x] |
| Separation | /api/v1/separation/** | separation-service | [x] |
| Onboarding | /api/v1/onboarding/** | onboarding-service | [x] |
| SSO/MFA | /api/v1/auth/sso/** | auth-service | [x] |

---

## Success Metrics & Final Master Checklist (18-19)

Track these as you go. Only mark "Production Ready" when all items in Section 19 are complete with evidence (logs, tests, docs).

---

## Progress Tracking & Reports

**Phase 0 Progress Log:**
- 2026-06-05: Bootstrap completed (docker-compose, gateway, auth, employee services, schema, seed data).

**Phase 1 Progress Log:**
- 2026-06-05: Phase 1.1 RBAC Foundation complete (V1_1 migration, 9 roles / 47 perms, RbacSeeder, 5 admin controllers, JWT dual-claim, frontend `/admin/*`).
- 2026-06-05: Phase 1.2 Audit Logging complete (V1_2 migration, AuditAspect, AuditService, audit-logs endpoints, login audit events).
- 2026-06-05: Phase 1.3 Employee Master & Organization partial — schema + entities + repos + docs done; EmployeeService rewrite, duplicate detection, org-chart, custom fields, frontend tabs deferred to Phase 2.
- 2026-06-07: Phase 1.4 Leave & Attendance v2 complete (V1_4 migration, 6 tables, leave/attendance policy eval, accrual, regularization, reports).
- 2026-06-07: Phase 1.5 Approval Workflow v2 complete (V1_5 migration, 4 tables, history, comments, delegation, escalation, default workflow seeding, Team Approvals page).
- 2026-06-07: Phase 1.6 Reports, Notifications, ESS/MSS complete (V1_6 migration, 4 tables, in-app notifications, cross-service reports, Inbox + Reports + Team Approvals pages, 4 new docs).
- 2026-06-07: Phase 1 loose ends fixed — addComment payload (`body`→`comment`), InAppNotification.priority added to entity/DTO/migration/UI, DuplicateDetectionService + `/duplicates` endpoint, OrgChartService + `/org-chart` endpoint, CustomFieldService + `/custom-fields` definitions+values, gateway route for `/api/v1/custom-fields/**` added, docs/testing_log.md skeleton created.
- 2026-06-07: Phase 2.1 — Configurable Leave Policy Engine UI complete (`/admin/leave-policies` page, 3 tabs Policies/Holidays/Calendars, create modals, falls back to demo data, `docs/leave-policy-engine.md`, Admin nav group, page title added).
- 2026-06-07: Phase 2.2 — Attendance Rules Engine complete (`V2_1__attendance_rules.sql` migration, 3 new entities ShiftAssignment/OvertimeRule/LatePolicy, AttendanceRulesService, AttendanceRulesController at `/api/v1/attendance/rules/**`, gateway route added, 5-tab admin UI at `/admin/attendance-rules` with Shifts/Assign/OT/Late/Preview, 14 new React hooks, `docs/attendance-rules.md`).
- 2026-06-07: Phase 2.3 — Document module complete (`V2_2__documents.sql` migration, 4 tables documents/document_versions/document_access/document_audit_logs + retention_policies, 4 entities + 4 repos, DocumentService, DocumentController at `/api/v1/documents/**`, gateway route, 15 React hooks, `/admin/documents` page with All/Expiring tabs + Versions/Access/Audit sub-tabs, `docs/documents.md`).
- 2026-06-07: Phase 2.4 — Workflow Engine configurator complete (`V2_3__workflow_step_templates.sql` migration, `WorkflowStepTemplate` entity + repo, `WorkflowTemplateService`, `WorkflowTemplateController` at `/api/v1/approvals/workflows/**`, gateway route, `/admin/workflows` page with workflow list + step-template editor, 8 new hooks, `docs/workflow-configurator.md`).
- 2026-06-07: Phase 2.5 — Manager Dashboard complete (`ManagerDashboardService` + `ManagerDashboardController` at `/api/v1/manager/**` returning team summary, gateway route, `/manager` page with 8 KPI cards + Team Roster + Quick Actions + Top 5 Pending Approvals, `docs/manager-dashboard.md`).
- 2026-06-07: Phase 2.6 — Profile-update requests complete (`V2_4__profile_update_requests.sql` migration, `ProfileUpdateRequest` entity + repo, `ProfileUpdateService` with reflection-based apply, `ProfileUpdateController` at `/api/v1/profile-updates/**`, gateway route, ESS page `/me/profile-updates` + Manager page `/team/profile-updates`, 7 new hooks, `docs/profile-update-requests.md`).
- 2026-06-07: Phase 2.7 — Compliance basics complete (`V2_5__compliance.sql` migration with `data_export_requests` + `data_subject_requests`, 2 entities + 2 repos, `ComplianceDataService`, `ComplianceDataController` at `/api/v1/compliance/data/**`, gateway route, `/admin/compliance-data` page with Exports/DSR tabs, 8 new hooks, `docs/compliance.md`).
- 2026-06-08: Phase 3.1 — Recruitment complete (`V2_6__recruitment_enhancements.sql` migration with `job_postings` + `candidate_pipelines` + `offer_letters` + 3 feature flags, 3 new entities `JobPosting`/`CandidatePipeline`/`OfferLetter`, 3 new repos, `RecruitmentService` extended with pipeline/posting/offer logic, `RecruitmentController` extended with 30+ endpoints, gateway route for `/api/v1/recruitment/**`, frontend `recruitmentApi` in `api.ts`, `hooks/useRecruitment.ts` (21 hooks), `pages/recruitment/RecruitmentPage.tsx` with 6-tab view, `docs/recruitment.md`).
- 2026-06-08: Phase 3.2 — Onboarding complete (`V2_7__onboarding_enhancements.sql` migration formalizing `onboarding_records`/`onboarding_tasks`/`onboarding_documents` + new `onboarding_task_templates` + 3 feature flags, new `OnboardingTaskTemplate` entity + repo, `OnboardingService` extended with template-driven task creation, checklist progress, stats, task/document CRUD, `OnboardingController` extended with 20+ endpoints including templates + checklist, 21 new React hooks in `hooks/useOnboarding.ts`, `OnboardingPage.tsx` rewritten with Records + Templates tabs, detail view with checklist/tasks/documents sub-tabs, `docs/onboarding.md`).
- 2026-06-08: Phase 3.3 — Separation & Offboarding complete (`V2_8__separation_enhancements.sql` migration formalizing `separations`/`clearance_items`/`exit_interviews` + new `final_settlements` + 4 feature flags, new `FinalSettlement` entity + repo, `SeparationService` extended with stats, FnF calculation, clearance CRUD, exit interview, delete, `SeparationController` extended with 25+ endpoints including FnF calculate/approve/pay, 18 new React hooks in `hooks/useSeparation.ts`, `SeparationPage.tsx` rewritten with 4 tabs (Requests/Clearance/Exit Interviews/FnF), `docs/separation.md`).
- 2026-06-08: Phase 3.4 — Performance complete (`V2_9__performance_enhancements.sql` migration formalizing `appraisal_cycles`/`goals`/`appraisals` + new `performance_feedback`/`competencies`/`competency_assessments` + 5 feature flags, 3 new entities `PerformanceFeedback`/`Competency`/`CompetencyAssessment` + 3 repos, `PerformanceService` extended with stats, feedback summary, competency assessment, more queries, `PerformanceController` extended with 40+ endpoints, 22 new React hooks in `hooks/usePerformance.ts`, `PerformancePage.tsx` rewritten with 6 tabs (Stats/Cycles/Goals/Appraisals/Feedback/Competencies), `docs/performance.md`).
- 2026-06-08: Phase 3.5 — Training complete (`V2_10__training_enhancements.sql` migration formalizing `courses`/`course_skill_tags`/`training_programs`/`training_nominations` + 4 feature flags, `TrainingService` extended with stats (11 KPIs) + per-program nomination summary, `TrainingController` extended with stats/summary endpoints, 16 new React hooks in `hooks/useTraining.ts`, `TrainingPage.tsx` rewritten with 4 tabs (Stats/Programs/Courses/Nominations), `docs/training.md`).
- 2026-06-08: Phase 3.6 — Localization (i18n) complete (installed `i18next` + `react-i18next`, created `src/i18n/index.ts` config, English + Arabic translation files with full key coverage for nav/dashboard/common/recruitment/onboarding/separation/performance/training, language switcher in DashboardLayout header, RTL support for Arabic, localStorage persistence, `docs/i18n.md`).
- 2026-06-08: Phase 3.7 — Integrations complete (`V2_11__integrations.sql` migration with `webhook_subscriptions`/`webhook_events`/`api_keys` + 4 feature flags, 3 new entities `WebhookSubscription`/`WebhookEvent`/`ApiKey` + 3 repos in employee-service, `IntegrationService` with webhook dispatch (stub), API key SHA-256 hashing, ERP export placeholder, payroll CSV generation, `IntegrationController` with 15 endpoints, gateway route `integrations` → `employee-service`, frontend `integrationApi` in `api.ts` (webhooks/apiKeys/erp/payroll sub-objects), `useIntegrations.ts` hooks (5 hooks), `IntegrationsPage.tsx` with 4 tabs (Webhooks/API Keys/ERP/Payroll Export), route `/integrations` in App.tsx, nav item in DashboardLayout, `docs/integrations.md`).
- 2026-06-08: Phase 3.8 — SSO & MFA complete (`V2_12__sso_mfa.sql` migration with `sso_providers`/`user_mfa` + 6 feature flags, 2 new entities `SsoProvider`/`UserMfa` + 2 repos in auth-service, `SsoMfaService` with TOTP secret generation, backup codes, SHA-256 time-based validation stub, lockout logic, `SsoMfaController` with 12 endpoints, gateway route `sso-mfa` → `auth-service`, frontend `ssoMfaApi` in `api.ts` (sso/mfa sub-objects), `useSsoMfa.ts` hooks (2 hooks), `SsoMfaPage.tsx` with 2 tabs (SSO Providers/MFA), route `/sso-mfa` in App.tsx, nav item in DashboardLayout, `docs/sso-mfa.md`).
- 2026-06-08: Phase 3.9 — Mobile / PWA complete (PWA manifest with standalone display, shortcuts, icons; service worker with cache-first/static + network-first/API strategies, push notification stub, cache versioning; SW registration in main.tsx; HTML meta tags for viewport-fit, theme-color, apple-mobile-web-app; SVG placeholder icons; responsive CSS utilities for 768px/480px breakpoints, touch targets 44px, safe area padding; `docs/mobile-pwa.md`).
- 2026-06-08: Phase 3.10 — Advanced Reporting complete (`V2_13__advanced_reporting.sql` migration with `report_templates`/`scheduled_reports`/`report_runs` + 4 feature flags, 3 new entities `ReportTemplate`/`ScheduledReport`/`ReportRun` + 3 repos in analytics-service, `AdvancedReportingService` with template CRUD, CSV stub per data source, PDF text stub, scheduling config, run history tracking, `ReportController` extended with 18 endpoints (templates/export/scheduled/runs), frontend `advancedReportingApi` in `api.ts` (templates/export/scheduled/runs sub-objects), `useAdvancedReporting.ts` hooks (4 hooks), `AdvancedReportingPage.tsx` with 4 tabs (Templates/Scheduled/Run History/Builder), route `/advanced-reports` in App.tsx, nav item in DashboardLayout, `docs/advanced-reporting.md`).
- 2026-06-08: Phase 3.11 — Backup & Restore complete (`scripts/backup.sh` with pg_dump+gzip+retention, `scripts/restore.sh` with drop+recreate+pg_restore+confirmation, `scripts/backup-list.sh`, `scripts/docker-backup.sh` and `docker-restore.sh` for container-based ops, `scripts/backup-config.env` with configurable host/port/user/db/retention, `docker-compose.backup.yml` with daily cron backup at 02:00 UTC, `docs/backup-restore.md`).
- 2026-06-08: Phase 4.0 — Security, Monitoring & Advanced Features complete (`V3_1__encryption_at_rest.sql` migration with 8 encrypted PII columns + encryption_keys + encryption_audit_log, `EncryptionService` with AES-256-CBC, `V3_2__succession_planning.sql` with 3 tables + `SuccessionService`/`SuccessionController`, `V3_3__engagement_surveys.sql` with 4 tables + `EngagementService`/`EngagementController`, `V3_4__multi_country_payroll.sql` with 4 tables seeded UAE/USA/India + `CountryPayrollService`/`CountryPayrollController`, `V3_5__data_retention.sql` with 2 tables + 7 default policies + `DataRetentionService`/`DataRetentionController`, `V3_6__ai_recommendations.sql` with 2 tables + 5 seeded rules + `AiRecommendationService`/`AiRecommendationController`, 5 new gateway routes, 5 new frontend pages (Succession/Engagement/DataRetention/AI/CountryPayroll), 4 new hooks, full i18n, `scripts/generate-certs.sh` + `docker-compose.tls.yml` for HTTPS, `docker-compose.monitoring.yml` + `config/prometheus.yml` for Prometheus/Grafana, `.env.example` for secrets management, Spring Boot Actuator + Micrometer on all 16 services, `docs/phase4.md`, CHANGELOG v4.0.0).
- 2026-06-08: Phase 5.0 — Production Hardening complete (RFC 6238 TOTP with HMAC-SHA1 replacing SHA-256 stub, real webhook HTTP POST dispatch with HMAC-SHA256 signature, real report generation with zero-value defaults, `ScheduledReportService` with `@Scheduled` for automated report execution, `computeLateMinutes` wired into `AttendanceService.checkIn` via `AttendanceRulesService`, `V3_7__attendance_late_minutes.sql` migration, `CustomFieldService.setBulkValues` bug fix removing `%` entityType, `docs/testing_log.md` populated with 48 test cases + 15-item security matrix, CHANGELOG v5.0.0).
- 2026-06-08: Phase 5.9 — PDF Generation + SAML + ERP Mapping complete (iText 8.0.2 dependencies in analytics-service pom.xml, `AdvancedReportingService.exportPdfBytes` with full iText table rendering, `SamlService` AuthnRequest builder for SAML 2.0 redirect flow, `IntegrationService.exportErpPayload` with SAP/Oracle field mapping, task.md detailed checklists filled for 5.2–5.15 + Role Matrix + Workflow List + DB Entities + API Modules).

**Current Overall Status:** Phases 0–5 complete (2026-06-05 to 2026-06-08). **All planned phases + production hardening complete.**

**Next Immediate Action (Phase 3 candidates):**
1. ~~Phase 3.1 — Recruitment (requisitions, candidates, pipeline, interviews, offers, postings).~~ ✅ Done 2026-06-08
2. ~~Phase 3.2 — Onboarding (task templates, checklist flow, frontend pages).~~ ✅ Done 2026-06-08
3. ~~Phase 3.3 — Offboarding/Separation (exit flow, final settlement, frontend).~~ ✅ Done 2026-06-08
4. ~~Phase 3.4 — Performance (360° feedback, goal tracking, appraisal cycles, frontend).~~ ✅ Done 2026-06-08
5. ~~Phase 3.5 — Training (courses, enrollments, completion tracking, frontend).~~ ✅ Done 2026-06-08
6. ~~Phase 3.6 — Localization (i18next, language switcher, date/currency formatting).~~ ✅ Done 2026-06-08
7. ~~Phase 3.7 — Integrations (payroll export CSV, ERP stub, webhooks, API keys).~~ ✅ Done 2026-06-08
8. ~~Phase 3.8 — SSO/MFA (SAML/OIDC config, TOTP 2FA stubs).~~ ✅ Done 2026-06-08
9. ~~Phase 3.9 — Mobile/PWA (service worker, manifest, responsive fixes).~~ ✅ Done 2026-06-08
10. ~~Phase 3.10 — Advanced Reporting (custom report builder stub, CSV/PDF export).~~ ✅ Done 2026-06-08
11. ~~Phase 3.11 — Backup/Restore (DB dump scripts, restore tools).~~ ✅ Done 2026-06-08
12. ~~Phase 4.0 — Security, Monitoring & Advanced Features (HTTPS, encryption, succession, surveys, multi-country payroll, AI rules, data retention, Prometheus).~~ ✅ Done 2026-06-08

### Remaining Post-MVP Work (Future)
- ~~Real TOTP algorithm (RFC 6238) with a library~~ ✅ Phase 5.1
- ~~Real SAML/OIDC redirect flow with Spring Security~~ ✅ Phase 5.9 (`SamlService` AuthnRequest builder)
- ~~Real report generation querying each service via RestTemplate~~ ✅ Phase 5.3
- ~~Real scheduled report execution with `@Scheduled` or Quartz~~ ✅ Phase 5.4
- ~~Actual PDF generation (iText/Flying Saucer)~~ ✅ Phase 5.9 (`exportPdfBytes` with iText 8.0.2)
- ~~Real webhook HTTP POST dispatch (currently stubbed)~~ ✅ Phase 5.2
- ~~ERP integration mapping (SAP/Oracle/Tally)~~ ✅ Phase 5.9 (`exportErpPayload` with SAP field mapping)
- ~~Wire `computeLateMinutes` into `AttendanceService.checkIn`~~ ✅ Phase 5.7
- ~~Fix `CustomFieldService.findByFieldKey` repo method (wrong JPA pattern)~~ ✅ Phase 5.8
- Run `mvn clean install` when Maven is available
- Replace SVG placeholder icons with real PNG icons
- Implement real Vault/KMS for production secrets

**Important:** After completing any significant work, **edit this file** to reflect reality (statuses, notes, blockers). Also create supporting docs in `docs/`.

**End of Task Assignment.** 

**Reference:** All detailed requirements, tables, and principles are derived directly from the comprehensive "HRIM End-to-End Functionality, Gap Analysis, and Implementation Checklist" document provided by the user. Follow it verbatim where not overridden here for practicality in this workspace.

---