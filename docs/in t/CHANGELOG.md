# Changelog

All notable changes to U Hr HRIM are documented here. The format is
based on [Keep a Changelog](https://keepachangelog.com/) and the
project adheres to [Semantic Versioning](https://semver.org/).

## [1.1.0] – 2026-06-05 — Phase 1.1 RBAC Foundation

### Added
- New database tables (additive migration `V1_1__rbac_foundation.sql`):
  `feature_flags`, `roles`, `permissions`, `role_permissions`,
  `user_roles`, `field_permissions`, `access_scopes`,
  `login_attempts`, `password_reset_tokens`. All have
  `IF NOT EXISTS` guards; the file is idempotent.
- 47 canonical permissions across all functional modules.
- 9 system roles (SUPER_ADMIN, HR_ADMIN, HR_MANAGER, HR_EXECUTIVE,
  PAYROLL_MANAGER, MANAGER, TEAM_LEAD, EMPLOYEE, AUDITOR) seeded by
  `RbacSeeder` with their default role → permission mappings.
- New admin REST endpoints (guarded by `@PreAuthorize`):
  - `GET/POST/PUT/DELETE /api/v1/admin/rbac/roles`
  - `GET/POST/PUT/DELETE /api/v1/admin/rbac/permissions`
  - `GET/POST/DELETE /api/v1/admin/rbac/user-roles`
  - `GET/POST/DELETE /api/v1/admin/rbac/field-permissions`
- Feature flag REST endpoints (GETs public, PUT requires
  `PERM_feature_flag.manage`):
  - `GET /api/v1/feature-flags`
  - `GET /api/v1/feature-flags/{key}`
  - `GET /api/v1/feature-flags/{key}/enabled`
  - `PUT /api/v1/feature-flags/{key}` body `{"enabled": true|false}`
- New auth endpoints:
  - `GET  /api/v1/auth/me` (returns CurrentUserResponse with roles + permissions)
  - `POST /api/v1/auth/password-reset/request` (public)
  - `POST /api/v1/auth/password-reset/confirm` (public)
- `RbacService` resolves the effective RBAC context for a user,
  supporting the legacy `users.role` column and the new
  `user_roles` table in parallel.
- `FeatureFlagService` with 30s in-process cache and well-known
  flag constants.
- `LoginAuditService` writes to `login_attempts` in
  `Propagation.REQUIRES_NEW` (gated by `feature.login_audit`).
- `PasswordResetService` issues SHA-256-hashed single-use tokens
  with 60-minute TTL.
- `FieldMaskingService` in `employee-service` (gated by
  `feature.field_permissions`) masks `dateOfBirth`, `personalEmail`,
  `mobile`, `bloodGroup`, `maritalStatus`.
- `AuthContext` helper in `employee-service` for permission-aware
  service code.
- Frontend: `usePermission` hook, `<PermissionGate>` component, and
  five new admin pages under `/admin/*` (Roles, Permissions,
  User-Roles, Field-Permissions, Feature-Flags).
- `docs/rbac_v2.md` rollout guide.
- `services/auth-service/src/test/.../RbacV2IntegrationTest.java`.

### Changed
- `JwtService` now has an overload accepting a `UserRbacContext`;
  when `feature.rbac.v2` is ON, the issued token carries `roles`
  and `perms` claims alongside the legacy `role` claim.
- `JwtAuthFilter` (in both `auth-service` and `employee-service`)
  builds Spring Security authorities from `roles` and `perms`
  claims, in addition to the legacy `role` claim.
- `AuthService.login` records success/failure via `LoginAuditService`
  and increments `users.failed_login_attempts` (5-attempt lockout
  preserved).
- `AuthController` gained `/me`, `/password-reset/*`, and
  consolidated `/login` + `/refresh`.
- `SecurityConfig` (auth-service) now uses
  `@EnableMethodSecurity(prePostEnabled = true)`; permitAll rules
  added for `/api/v1/feature-flags` (GET only) and the
  password-reset endpoints.
- `api-gateway/application.yml` adds routes for
  `/api/v1/feature-flags/**` and `/api/v1/admin/rbac/**` → auth-service.
- `authStore.ts` persists `roles[]` and `permissions[]` in local
  storage; `User` interface extended.

### Backward Compatibility
- `users.role` column is unchanged. Legacy tokens still grant the
  single `ROLE_<role>` authority.
- `@PreAuthorize("hasRole('SUPER_ADMIN')")` continues to work.
- All new tables are additive; the migration is safe to re-run.
- The new behaviour is fully gated by `feature.rbac.v2` (default
  OFF) — production requires an explicit opt-in via the admin API.

### Rollback
- `database/migrations/V1_1__rbac_foundation_rollback.sql` drops
  the 9 new tables in FK-safe order.
- Setting `feature.rbac.v2` back to OFF reverts JWT issuance to the
  legacy shape immediately (no re-deploy needed).

## [1.2.0] – 2026-06-05 — Phase 1.2 Audit Logging

### Added
- `database/migrations/V1_2__audit_extended.sql` (additive, idempotent)
  extends `audit_logs` with: `actor_username`, `actor_role`,
  `company_id`, `module`, `outcome` (SUCCESS/FAILURE/DENIED),
  `http_method`, `path`, `request_id`, `correlation_id`,
  `duration_ms`, `error_message`, `user_agent`, `changed_fields`,
  `metadata`. New indexes: `actor_username`, `module`, `outcome`,
  `company_id`, `request_id`, `created_at DESC`. New feature flag
  `feature.audit.extended` (default OFF).
- `database/migrations/V1_2__audit_extended_rollback.sql` (new).
- `com.uhr.auth.audit.Auditable` annotation for marking
  service / controller methods whose invocation should be recorded.
- `com.uhr.auth.audit.AuditAspect` AOP aspect (Spring AOP via
  `@Aspect` / `@Around`) that intercepts `@Auditable` methods and
  records outcome, duration_ms, error_message automatically.
- `com.uhr.auth.audit.AuditService` (writes use
  `Propagation.REQUIRES_NEW` so audit failures never roll back the
  business transaction).
- `com.uhr.auth.audit.AuditLog` entity + `AuditLogRepository`
  (with a multi-filter `search(...)` query and a
  `findTop100ByActorUsernameOrderByCreatedAtDesc` hot path).
- `com.uhr.auth.audit.AuditLogDto` and
  `com.uhr.auth.controller.AuditLogController` exposing
  `GET /api/v1/audit-logs` and `GET /api/v1/audit-logs/recent`
  (gated by `PERM_audit.read`).
- AuthService explicitly records `LOGIN_SUCCESS` and `LOGIN_FAILURE`
  (with reason) for every login flow.
- `@Auditable` annotation wired into all role, permission,
  user-role, and feature-flag mutation endpoints.

### Changed
- `api-gateway` `application.yml` now routes
  `/api/v1/audit-logs/**` to `auth-service`.

### Backward Compatibility
- All Phase 1.2 columns are `NULLABLE`; existing rows are valid.
- The new `feature.audit.extended` flag is OFF by default; the
  AOP aspect is a no-op when the flag is off.
- No existing column or index is dropped.

### Rollback
- Run `V1_2__audit_extended_rollback.sql` (drops the new columns
  and indexes; legacy data preserved).
- Toggle `feature.audit.extended` back to OFF (no re-deploy).

## [1.3.0] – 2026-06-05 — Phase 1.3 Employee Master & Organization

### Added
- `database/migrations/V1_3__employee_master.sql` (additive, idempotent)
  adding 9 tables:
  `employee_personal_details`, `employee_contact_details`,
  `employee_job_details`, `employment_history`, `reporting_lines`,
  `locations`, `legal_entities`, `teams`, `job_titles`. The
  `employees` table itself is **not modified**; all new tables link
  back to it via `employee_id`. Late-bound FK constraints
  (`job_title_id`, `legal_entity_id`, `team_id`, `location_id`) are
  added in a `DO $$ ... $$` block after the referenced tables exist.
  Partial unique index on
  `reporting_lines(employee_id) WHERE line_type='PRIMARY' AND effective_to IS NULL`
  enforces at-most-one open primary line per employee.
- `database/migrations/V1_3__employee_master_rollback.sql` (new).
- 9 JPA entities in `services/employee-service/.../entity/`:
  `EmployeePersonalDetails`, `EmployeeContactDetails`,
  `EmployeeJobDetails`, `EmploymentHistory`, `ReportingLine`,
  `Location`, `LegalEntity`, `Team`, `JobTitle`.
- 9 repositories in `services/employee-service/.../repository/` with
  effective-dating queries and duplicate-detection hooks
  (`findAllByPersonalEmailIgnoreCase`, `findAllByMobile`,
  `countByDepartmentIdAndEmploymentStatus`, `findActivePrimary`,
  `findActiveForManager`).
- `docs/employee-master.md` operations guide.

### Changed
- `database/schema.sql` updated to inline the new tables for fresh
  installs.

### Backward Compatibility
- No existing table, column, index, or constraint is modified.
- Existing employees keep working without any code change.
- New tables are empty until the Phase 1.3 follow-up (EmployeeService
  rewrite + backfill) runs.

### Rollback
- Run `V1_3__employee_master_rollback.sql` to drop the 9 new tables.

### Deferred to follow-up
- `EmployeeService` rewrite to populate the new tables
- `DuplicateDetectionService`
- Org-chart endpoint (`/api/v1/org-chart/**`)
- Custom fields
- Frontend tabs (Locations, Legal Entities, Teams, Job Titles; Employee
  Personal/Contact/Job detail tabs; Org-chart visualisation)

## [1.4.0] – 2026-06-07 — Phase 1.4 Leave & Attendance v2

### Added
- `database/migrations/V1_4__leave_attendance_v2.sql` (additive, idempotent) — 6 new tables: `holiday_calendars`, `holidays`, `leave_policies`, `leave_policy_assignments`, `leave_accrual_ledger`, `attendance_regularizations`. Seed data: India 2026 calendar (Republic Day, Independence Day, Gandhi Jayanti, Diwali, Christmas) + default Standard HR policy (12 CL / 12 SL / 24 EL) bound to `EMP-001`.
- `database/migrations/V1_4__leave_attendance_v2_rollback.sql`.
- `leave-service` 5 new entities: `Holiday`, `HolidayCalendar`, `LeavePolicy`, `LeavePolicyAssignment`, `LeaveAccrualLedger`.
- 3 new services: `HolidayService`, `LeavePolicyService`, `AccrualService` (idempotent monthly accrual).
- `LeaveService` rewritten with policy evaluation, balance reservation, fail-soft `ApprovalClient`.
- New endpoints (all `feature.leave.*` flag-gated):
  - `GET/POST /api/v1/leave/holiday-calendars`
  - `GET/POST /api/v1/leave/holidays`
  - `GET/POST /api/v1/leave/policies`
  - `GET /api/v1/leave/policy-assignments/employee/{id}`
  - `GET/POST /api/v1/leave/accrual/{employeeId}`
  - `GET /api/v1/leave/balances/{employeeId}?year=2026`
  - `POST /api/v1/leave/evaluate` (dry-run policy check)
  - `GET /api/v1/leave/reports/{employee|team}/{id}`
- `attendance-service`:
  - `AttendanceRegularization` entity + repo
  - `RegularizationService` with `applyLateCheck()`
  - New endpoints:
    - `GET/POST /api/v1/attendance/regularizations`
    - `GET /api/v1/attendance/regularizations/employee/{id}`
    - `PUT /api/v1/attendance/regularizations/{id}/approve|reject`
    - `GET /api/v1/attendance/reports/{employee|team|late}`
- DTOs: `LeaveApplicationRequest`, `LeaveDecisionRequest`, `LeaveBalanceSummary`, `LeavePolicyEvaluationResult`, `RegularizationRequest`.
- `RestClientConfig` + `ApprovalClient` (RestTemplate-based) in both services.
- `LeaveFeatureFlags` and `AttendanceFeatureFlags` constants classes.
- 9 new feature flag rows in `feature_flags` table.

### Changed
- `database/schema.sql` updated to inline V1_4 tables for fresh installs.

### Frontend
- `useLeave` extended with `useLeaveBalanceSummary`, `useHolidays`, `useHolidayCalendars`, `useLeavePolicies`, `useMyPolicyAssignments`, `useMyAccrual`, `useEvaluateLeave`, `useEmployeeLeaveReport`.
- `useAttendance` extended with `useMyRegularizations`, `useCreateRegularization`, `useApproveRegularization`, `useRejectRegularization`, `useEmployeeAttendanceReport`, `useTeamAttendanceReport`.
- `MyLeavePage` now uses real balances + holiday sidebar + policy info + "Check Eligibility" dry-run before submit.
- `MyAttendancePage` adds Regularization request modal and recent regularizations table.

### Backward Compatibility
- All migrations additive, no existing column altered.
- Legacy `LeaveService` and `AttendanceService` controller paths still work; new endpoints are additive.
- `feature.leave.policy.eval.enabled = false` falls back to legacy "balance only" check.

### Rollback
- Run `V1_4__leave_attendance_v2_rollback.sql`. Frontend remains on legacy data.

## [1.5.0] – 2026-06-07 — Phase 1.5 Approval Workflow v2

### Added
- `database/migrations/V1_5__approval_workflow_v2.sql` (additive, idempotent) — 4 new tables: `workflow_history`, `approval_delegations`, `workflow_escalations`, `workflow_step_actions`.
- `database/migrations/V1_5__approval_workflow_v2_rollback.sql`.
- `approval-service` 4 new entities + repos: `WorkflowHistory`, `ApprovalDelegation`, `WorkflowEscalation`, `WorkflowStepAction`.
- `ApprovalStep` and `ApprovalRequest` extended: `assignedToUserId`, `escalationLevel`, `finalDecisionBy`, `slaHours`, `comment`, `payload`.
- `ApprovalService` rewritten with: history tracking, comments, delegation honour, escalation tick, default workflow seeding (LEAVE_APPROVAL / ATTENDANCE_REGULARIZATION / EXPENSE_APPROVAL / SEPARATION_APPROVAL).
- New endpoints:
  - `GET /api/v1/approvals/open`
  - `GET /api/v1/approvals/by-entity/{type}/{id}`
  - `GET /api/v1/approvals/{id}/history`
  - `GET/POST /api/v1/approvals/{id}/comments`
  - `POST /api/v1/approvals/workflows/seed`
  - `GET /api/v1/approvals/delegations`
  - `GET /api/v1/approvals/delegations/delegate/{userId}`
  - `POST /api/v1/approvals/delegations`
  - `PUT /api/v1/approvals/delegations/{id}/revoke`
- New `DelegationController`.
- `ApprovalFeatureFlags` constants class.
- 5 new feature flag rows: `approval.escalation.enabled`, `approval.delegation.enabled`, `approval.workflow.seed.on.startup`, `approval.history.retained_days`, `approval.sla.default_hours`.

### Changed
- `database/schema.sql` updated.

### Frontend
- `useApprovals` extended with `useApprovalHistory`, `useApprovalComments`, `useAddApprovalComment`, `useOpenApprovals`, `useEntityApprovals`, `useSeedWorkflows`, `useDelegations`, `useMyDelegations`, `useCreateDelegation`, `useRevokeDelegation`.
- `MyApprovalsPage` adds a **View** modal showing workflow history + comment thread + post-comment.
- New `pages/team/TeamApprovalsPage.tsx` (MSS) with filterable team requests, **Delegate Authority** modal, and active delegations table.

### Backward Compatibility
- `decide()` and `submit()` unchanged at the API surface.
- Existing approval data remains valid; new columns are nullable.

### Rollback
- Run `V1_5__approval_workflow_v2_rollback.sql`.

## [1.6.0] – 2026-06-07 — Phase 1.6 Reports, Notifications, ESS & MSS

### Added
- `database/migrations/V1_6__notifications_reports_ess_mss.sql` — 4 new tables: `in_app_notifications`, `notification_preferences`, `report_definitions`, `saved_reports`. Seed 5 report definitions (headcount, leave, attendance, audit, summary).
- `database/migrations/V1_6__notifications_reports_ess_mss_rollback.sql`.
- `notification-service`:
  - `InAppNotification` entity + repo
  - `InAppNotificationService` (create / list / unread count / mark read / bulk read / delete)
  - `InAppNotificationController` (7 endpoints)
  - `InAppNotificationRequest` DTO
  - `NotificationFeatureFlags` constants class
- `analytics-service`:
  - `ServiceClientConfig` (RestTemplate bean)
  - `ReportService` (cross-service aggregation with live + fallback)
  - `ReportController` (definitions, employees, leave, attendance, audit, summary)
  - `application.yml` extended with DB config + service URLs
  - `AnalyticsFeatureFlags` constants class
- `api-gateway` `application.yml` extended with 7 new routes (regularizations, leave policies/holidays, delegations, in-app notifications).
- 8 new feature flag rows for in-app / email / reports / ESS / MSS.

### Changed
- `database/schema.sql` updated with V1_6 tables + flag inserts.

### Frontend
- `useNotifications` extended with in-app hooks: `useInAppNotifications`, `useUnreadInApp`, `useUnreadInAppCount`, `useMarkInAppRead`, `useMarkAllInAppRead`, `useDeleteInApp`.
- New `useReports` hook: `useReportDefinitions`, `useEmployeeReport`, `useLeaveReport`, `useAttendanceReport`, `useAuditReport`, `useReportSummary`.
- New `pages/notifications/InboxPage.tsx` — bell-icon inbox with mark-read, mark-all-read, delete.
- New `pages/reports/ReportsPage.tsx` — 5-tab report view (Summary / Employees / Leave / Attendance / Audit) with date filter, "Source: live | fallback" badge, bar charts.
- New `pages/team/TeamApprovalsPage.tsx` (also covered by 1.5) — MSS.
- `DashboardLayout` sidebar extended with **Reports**, **Inbox**, **Team Approvals** links.
- `App.tsx` registers `/me/inbox`, `/team/approvals`, `/reports` routes.

### Documentation
- `docs/leave-attendance.md` — Phase 1.4 deep-dive.
- `docs/approval-workflow.md` — Phase 1.5 deep-dive.
- `docs/notifications.md` — Phase 1.6 notifications + reports.
- `docs/ess-mss.md` — end-user guide for self-service and manager flows.

### Backward Compatibility
- Email + existing notification APIs unchanged; in-app is purely additive.
- `analytics-service` legacy `/analytics/**` endpoints preserved.
- `feature.analytics.reports.crossService = false` skips live calls.

### Rollback
- Run `V1_6__notifications_reports_ess_mss_rollback.sql`. Frontend routes 404 cleanly; legacy pages unaffected.


## [1.0.0] – 2026-06-05 — Phase 0 Bootstrap

## [1.7.0] � 2026-06-07 � Phase 1.3 follow-up + Phase 2.1

### Fixed
- MyApprovalsPage comment payload renamed ody ? comment to match the
  backend WorkflowStepActionRequest schema (was rejected with 400).
- InAppNotification entity, DTO, service, migration, and InboxPage now
  use a priority field (LOW/NORMAL/HIGH/URGENT) for badge styling.

### Added
- employee-service Phase 1.3 follow-up: DuplicateDetectionService +
  POST /api/v1/employees/duplicates/quick-check and GET /api/v1/employees/{id}/duplicates.
- OrgChartService + OrgChartController (GET /api/v1/org-chart,
  GET /api/v1/org-chart/{id}/subtree, GET /api/v1/org-chart/{id}/path).
- CustomFieldService + CustomFieldController + EntityCustomFieldDef/
  EntityCustomFieldValue entities + V2_0__custom_fields.sql migration.
- pi-gateway route for /api/v1/custom-fields/** ? employee-service.
- docs/testing_log.md skeleton (20-row test matrix + phase entries).
- **Phase 2.1**: HR-side Leave Policy Engine UI at /admin/leave-policies
  (tabs for Policies / Holidays / Calendars + create modals). Reuses the
  Phase 1.4 leave-service endpoints. Docs in docs/leave-policy-engine.md.

### Rollback
- V2_0__custom_fields.sql has a _rollback.sql companion; the
  org-chart / duplicates / custom-fields controllers are feature-flagged
  and can be disabled by deleting the new admin link in DashboardLayout.tsx.

## [1.8.0] � 2026-06-07 � Phase 2.2 Attendance Rules Engine

### Added
- database/migrations/V2_1__attendance_rules.sql (+ rollback) for
  shift_assignments, overtime_rules, geo_fence_zones, late_policies.
- ttendance-service entities: ShiftAssignment, OvertimeRule, LatePolicy.
- Repos: ShiftAssignmentRepository, OvertimeRuleRepository, LatePolicyRepository.
- AttendanceRulesService (CRUD + computeLateMinutes helper).
- AttendanceRulesController at /api/v1/attendance/rules/** exposing
  full CRUD for shifts/OT/late policies + per-employee shift assignment
  + /preview-late dry-run endpoint.
- Gateway route for /api/v1/attendance/rules/** ? ttendance-service.
- Feature flags: eature.attendance.shifts, eature.attendance.overtime,
  eature.attendance.geo_fence (all default true).
- Frontend /admin/attendance-rules page with 5 tabs (Shifts, Assign Shift,
  Overtime, Late Policies, Preview Late) + 14 new React hooks.
- docs/attendance-rules.md.

### MVP boundary
- No scheduled OT recalculation; no email/push on late punch;
  geo_fence_zones is table-only (no distance check on check-in yet).
- Late-penalty is reported but not yet deducted from payroll.

### Rollback
- Run V2_1__attendance_rules_rollback.sql.
- Remove the /admin/attendance-rules route from App.tsx and
  remove the link in DashboardLayout.tsx.

## [1.9.0] � 2026-06-07 � Phase 2.3 Document Module

### Added
- database/migrations/V2_2__documents.sql (+ rollback) for
  documents, document_versions, document_access,
  document_audit_logs, etention_policies + 3 feature flags.
- employee-service entities: Document, DocumentVersion,
  DocumentAccess, DocumentAuditLog.
- Repos + DocumentService (CRUD, versioning, access, audit,
  indExpiringWithin).
- DocumentController at /api/v1/documents/** with full CRUD,
  version upload, access grant/revoke, audit, expiry scan, and
  download-metadata stub.
- Gateway route for /api/v1/documents/** ? employee-service.
- Frontend /admin/documents page with **All** / **Expiring** tabs
  + detail modal with **Versions** / **Access** / **Audit** sub-tabs,
  Upload-New-Version + Grant-Access + Archive + Delete actions.
- 15 new React hooks in hooks/useDocuments.ts.
- docs/documents.md.

### MVP boundary
- storage_path is a plain string; no S3/MinIO/streaming yet
  (download endpoint returns metadata).
- No scheduled cron for expiry alerts (call GET /expiring?days=N
  manually or wire a Spring @Scheduled job in a later phase).
- No antivirus / virus scan / chunked upload.

### Rollback
- Run V2_2__documents_rollback.sql.
- Remove /admin/documents route + nav link.

## [2.0.0] � 2026-06-07 � Phase 2.4 Workflow Engine Configurator

### Added
- database/migrations/V2_3__workflow_step_templates.sql (+ rollback) for
  workflow_step_templates table + eature.approval.workflow_templates flag.
- pproval-service entity: WorkflowStepTemplate.
- Repo: WorkflowStepTemplateRepository.
- WorkflowTemplateService (workflow CRUD + step-template replace).
- WorkflowTemplateController at /api/v1/approvals/workflows/** with
  full workflow CRUD + GET/PUT step-template endpoints.
- Gateway route for /api/v1/approvals/workflows/** ? pproval-service.
- Frontend /admin/workflows page with workflow list + step-template editor,
  "Seed Defaults" button calling POST /api/v1/approvals/seed.
- 8 new React hooks in hooks/useWorkflows.ts.
- docs/workflow-configurator.md.

### MVP boundary
- Step templates are *advisory*; the request-time ApprovalStep rows are
  still created by ApprovalService.submit() using the existing hard-coded
  logic. Wiring the template into the step-creation path is a follow-up.

### Rollback
- Run V2_3__workflow_step_templates_rollback.sql.
- Remove /admin/workflows route + nav link.

## [2.1.0] � 2026-06-07 � Phase 2.5 Manager Dashboard

### Added
- employee-service ManagerDashboardService (builds team summary
  from eporting_lines and employees).
- ManagerDashboardController at /api/v1/manager/** with
  /team-summary?managerId= and /team/{managerId}/direct-reports.
- Gateway route /api/v1/manager/** ? employee-service.
- Frontend /manager page with 8 KPI cards (Team Size, Active, Pending
  Approvals, Active Delegations, On Leave, Late, OT Alerts, Expiring
  Docs 30d), Team Roster table, Quick Actions sidebar, and Top-5
  Pending Approvals table.
- hooks/useManager.ts (useTeamSummary, useDirectReports).
- docs/manager-dashboard.md.

### MVP boundary
- Cross-service KPIs (on-leave, late, OT) are placeholder zeros.
- No team leave calendar heatmap yet.
- No birthday/anniversary widget.

### Rollback
- Delete ManagerDashboardService + ManagerDashboardController.
- Remove the /api/v1/manager/** gateway route.
- Remove the /manager route + nav link.

## [2.2.0] � 2026-06-07 � Phase 2.6 Profile-Update Requests

### Added
- database/migrations/V2_4__profile_update_requests.sql (+ rollback) for
  profile_update_requests table + eature.ess.profile_update flag.
- employee-service entity: ProfileUpdateRequest.
- Repo: ProfileUpdateRequestRepository.
- ProfileUpdateService (submit, approve, reject, cancel + reflection-based
  field write into Employee / EmployeeContactDetails).
- ProfileUpdateController at /api/v1/profile-updates/** with full
  employee-side + manager-side endpoints.
- Gateway route for /api/v1/profile-updates/** ? employee-service.
- Frontend:
  - pages/ess/ProfileUpdatesPage.tsx (/me/profile-updates)
  - pages/team/TeamProfileUpdatesPage.tsx (/team/profile-updates)
  - 7 new React hooks in hooks/useProfileUpdates.ts.
- docs/profile-update-requests.md.

### MVP boundary
- Reflection-based field write is brittle to entity renames.
- One field per request (no bulk).
- No file attachments (Phase 2.3 documents module can be reused later).

### Rollback
- Run V2_4__profile_update_requests_rollback.sql.
- Remove /me/profile-updates + /team/profile-updates routes + nav links.

## [2.3.0] � 2026-06-07 � Phase 2.7 Compliance Basics

### Added
- database/migrations/V2_5__compliance.sql (+ rollback) for
  data_export_requests and data_subject_requests + 3 feature flags.
- compliance-service entities: DataExportRequest, DataSubjectRequest.
- Repos: DataExportRequestRepository, DataSubjectRequestRepository.
- ComplianceDataService (submit/approve/reject exports, open/update DSR).
- ComplianceDataController at /api/v1/compliance/data/** with full
  export + DSR workflow endpoints.
- Gateway route for /api/v1/compliance/data/** ? compliance-service.
- Frontend /admin/compliance-data page with **Data Exports** /
  **Data Subject Requests** tabs + modals.
- 8 new React hooks in hooks/useCompliance.ts.
- docs/compliance.md.

### MVP boundary
- Export is a placeholder path (no actual zip generation).
- DSR transitions are manual buttons.
- Retention-policy enforcement (auto-purge cron) is a follow-up.

### Rollback
- Run V2_5__compliance_rollback.sql.
- Remove /admin/compliance-data route + nav link.

## [2.4.0] – 2026-06-08 — Phase 3.1 Recruitment

### Added
- database/migrations/V2_6__recruitment_enhancements.sql (+ rollback) for
  job_postings, candidate_pipelines, offer_letters + 3 feature flags.
- recruitment-service entities: JobPosting, CandidatePipeline, OfferLetter.
- Repos: JobPostingRepository, CandidatePipelineRepository, OfferLetterRepository.
- RecruitmentService extended with pipeline stage tracking, posting
  publish workflow, and offer letter status transitions.
- RecruitmentController extended with 30+ endpoints:
  - Requisitions CRUD (5 endpoints).
  - Candidates CRUD + by-requisition lookup (5 endpoints).
  - Interviews CRUD + scheduling (4 endpoints).
  - Pipeline stats + enter/reject stage (4 endpoints).
  - Offers CRUD + send/accept/reject (6 endpoints).
  - Postings CRUD + publish (4 endpoints).
- Gateway route for /api/v1/recruitment/** → recruitment-service.
- Frontend recruitmentApi in api.ts (full client).
- hooks/useRecruitment.ts — 21 React hooks (requisitions, candidates,
  interviews, postings, pipeline, offers).
- pages/recruitment/RecruitmentPage.tsx — 6-tab view: Requisitions,
  Candidates, Pipeline, Interviews, Offers, Postings. Pipeline tab
  includes stage stats cards and stage-history table.
- docs/recruitment.md.

### Pipeline Stages
APPLIED → SCREENING → SHORTLISTED → INTERVIEW → OFFER → HIRED.
Rejection available at any stage.

### MVP boundary
- No email sending (offer "send" just changes status).
- No background jobs or resume parsing.
- No external job board integration.
- Pipeline auto-advance on interview pass is a follow-up.
- Candidate source is a plain enum (no channel analytics).

### Rollback
- Run V2_6__recruitment_enhancements_rollback.sql.
- Remove /recruitment route + nav link.

## [2.5.0] – 2026-06-08 — Phase 3.2 Onboarding

### Added
- database/migrations/V2_7__onboarding_enhancements.sql (+ rollback) for
  onboarding_records, onboarding_tasks, onboarding_documents (formalized)
  + onboarding_task_templates (new) + 3 feature flags.
- onboarding-service entity: OnboardingTaskTemplate.
- Repo: OnboardingTaskTemplateRepository.
- OnboardingService extended with:
  - Template-driven task creation on record creation.
  - Checklist progress endpoint (total/completed/pending/overdue/percent).
  - Stats endpoint (active, pre-joining, day1, probation, completed).
  - Full task CRUD + update.
  - Record update + delete.
  - Template CRUD + by-stage lookup.
- OnboardingController extended with 20+ endpoints:
  - Records: list, get, create, update, stage, complete, delete, stats.
  - Tasks: list, create, update, complete, delete, checklist progress.
  - Documents: list, upload, verify.
  - Templates: list, by-stage, create, update, delete.
- Gateway route for /api/v1/onboarding/** (already existed).
- Frontend onboardingApi extended in api.ts (update, delete, stats,
  updateTask, deleteTask, checklist, templates, templatesByStage,
  createTemplate, updateTemplate, deleteTemplate).
- hooks/useOnboarding.ts — 21 React hooks (records, tasks, documents,
  checklists, templates).
- OnboardingPage.tsx rewritten with:
  - Records tab: stats cards (6 KPIs), record list, create modal,
    detail view with stage controls + checklist/tasks/documents sub-tabs.
  - Templates tab: template list with create/delete, stage/department/role
    fields, sort order, active toggle.
- docs/onboarding.md.

### Task Template Logic
When a new onboarding record is created, the service checks for active
task templates matching the company. If templates exist, tasks are
created from them. If no templates exist, 10 default tasks are created.

### MVP boundary
- No email/Slack notifications on stage change.
- No IT provisioning integration.
- Document upload is a stub (no file storage).
- Probation tracking is manual (no auto-reminders).
- Buddy assignment is a string field (not linked to employee records).

### Rollback
- Run V2_7__onboarding_enhancements_rollback.sql.
- Remove /onboarding route + nav link.

## [2.6.0] – 2026-06-08 — Phase 3.3 Separation & Offboarding

### Added
- database/migrations/V2_8__separation_enhancements.sql (+ rollback) for
  separations, clearance_items, exit_interviews (formalized) +
  final_settlements (new) + 4 feature flags.
- separation-service entity: FinalSettlement.
- Repo: FinalSettlementRepository.
- SeparationService extended with:
  - Stats endpoint (total, pending, approved, cleared, thisMonth,
    thisQuarter, resignations, terminations).
  - FnF calculation (notice days, encashment, gratuity, deductions, net).
  - FnF approve + mark paid.
  - Clearance item CRUD + mark completed + delete.
  - Exit interview recording.
  - Separation delete.
  - Default clearance items on creation (9 tasks across HR/IT/Finance/Admin).
- SeparationController extended with 25+ endpoints:
  - Records: list, get, create, update, status, delete, stats.
  - Clearance: list, add, update, complete, delete.
  - Exit interviews: list, conduct.
  - FnF: get, calculate, approve, pay.
- Frontend separationApi extended in api.ts (request, create, update,
  updateStatus, delete, stats, clearance, addClearance, updateClearance,
  completeClearance, deleteClearance, exitInterviews, conductExitInterview,
  fnf, calculateFnf, approveFnf, payFnf).
- hooks/useSeparation.ts — 18 React hooks (requests, clearance, exit
  interviews, FnF).
- SeparationPage.tsx rewritten with 4 tabs: Requests (stats cards +
  table + status transitions + detail view with clearance/exit/FnF),
  Clearance (per-separation item list), Exit Interviews (conduct + list),
  Final Settlement (calculate/approve/pay with table).
- docs/separation.md.

### Default Clearance Items
9 tasks auto-created: Return ID Card, Return Assets, Revoke Access,
Return Laptop, Return Phone, Clear Dues, Return Credit Card,
Return Parking Pass, Return Library Books.

### MVP boundary
- FnF calculation is a stub (flat-rate formula).
- No payroll integration for disbursement.
- No email notifications.
- Exit interview is plain text (no structured questionnaire).
- Clearance is manual (no automated escalation).

### Rollback
- Run V2_8__separation_enhancements_rollback.sql.
- Remove /separation route + nav link.

## [2.7.0] – 2026-06-08 — Phase 3.4 Performance Management

### Added
- database/migrations/V2_9__performance_enhancements.sql (+ rollback) for
  appraisal_cycles, goals, appraisals (formalized) + performance_feedback,
  competencies, competency_assessments (new) + 5 feature flags.
- performance-service entities: PerformanceFeedback, Competency,
  CompetencyAssessment.
- Repos: PerformanceFeedbackRepository, CompetencyRepository,
  CompetencyAssessmentRepository.
- PerformanceService extended with:
  - Stats endpoint (goals achieved/in-progress/draft, appraisals
    completed/pending by role, avg final rating).
  - Goals by employee, by cycle.
  - Appraisals by employee, by cycle.
  - Feedback: by employee, by appraisal, by cycle, summary
    (avg by relationship + overall).
  - Competencies: list by company, CRUD.
  - Competency assessments: by employee, by employee+cycle, CRUD.
- PerformanceController extended with 40+ endpoints across all modules.
- Frontend performanceApi extended in api.ts (stats, cycles CRUD,
  goals CRUD + by employee/cycle, appraisals CRUD + calculate,
  feedback CRUD + summary, competencies CRUD, assessments).
- hooks/usePerformance.ts — 22 React hooks (stats, cycles, goals,
  appraisals, feedback, competencies, assessments).
- PerformancePage.tsx rewritten with 6 tabs: Stats (10 KPI cards),
  Cycles (CRUD table), Goals (CRUD table with categories), Appraisals
  (table + calculate final), Feedback (summary + table + submit modal),
  Competencies (CRUD table).
- docs/performance.md.

### Final Rating Calculation
Integer average of self + manager + hr ratings. Auto-sets status to
COMPLETED when all three ratings are present.

### Feedback Summary
Groups feedback by relationship (PEER, MANAGER, DIRECT_REPORT, SUBJECT)
and computes average rating per group + overall average.

### MVP boundary
- No email notifications.
- No calibration/ranking views.
- Competency assessment is manual (no auto-linking to appraisals).
- No performance improvement plan (PIP) tracking.

### Rollback
- Run V2_9__performance_enhancements_rollback.sql.
- Remove /performance route + nav link.

## [2.8.0] – 2026-06-08 — Phase 3.5 Training & Development

### Added
- database/migrations/V2_10__training_enhancements.sql (+ rollback) for
  courses, course_skill_tags, training_programs, training_nominations
  (formalized) + 4 feature flags.
- TrainingService extended with:
  - Stats endpoint (11 KPIs: programs by status, courses mandatory,
    nominations by status, avg score, certificates issued).
  - Per-program nomination summary (nomination/completed/dropped counts).
- TrainingController extended with stats + summary endpoints.
- Frontend trainingApi extended in api.ts (stats, programs CRUD,
  nominations CRUD + approve/complete/drop, courses CRUD, by-company
  lookups, nominations summary).
- hooks/useTraining.ts — 16 React hooks (stats, programs, courses,
  nominations).
- TrainingPage.tsx rewritten with 4 tabs: Stats (11 KPIs + per-program
  nomination summary), Programs (CRUD table), Courses (card grid with
  mandatory badge), Nominations (table + approve/complete/drop +
  nominate modal + complete modal with score + certificate).
- docs/training.md.

### MVP boundary
- No actual content hosting (courses have URL only).
- No e-learning player or quiz engine.
- No automated certificate generation.
- No budget tracking integration.

### Rollback
- Run V2_10__training_enhancements_rollback.sql.
- Remove /training route + nav link.

## [2.9.0] – 2026-06-08 — Phase 3.6 Internationalization (i18n)

### Added
- Installed `i18next` and `react-i18next` packages.
- src/i18n/index.ts — i18next configuration with language persistence
  in localStorage (key `uhr-language`), fallback to English.
- src/i18n/locales/en.json — English translations covering nav,
  dashboard, common, recruitment, onboarding, separation, performance,
  training modules.
- src/i18n/locales/ar.json — Arabic translations (full coverage).
- Language switcher in DashboardLayout header (next to theme toggle).
- RTL support: auto-sets `document.dir = 'rtl'` when Arabic is selected.
- docs/i18n.md.

### MVP boundary
- Only English and Arabic included.
- No date/currency/number formatting per locale.
- RTL support is basic (CSS direction only).

### Rollback
- Remove src/i18n/ directory.
- Remove `import './i18n'` from main.tsx.
- Remove language switcher from DashboardLayout.tsx.

---

## [3.7.0] – 2026-06-08 — Phase 3.7 Integrations

### Added
- New database tables (`V2_11__integrations.sql`):
  `webhook_subscriptions`, `webhook_events`, `api_keys`.
  All `IF NOT EXISTS`; idempotent.
- 4 feature flags: `feature.integrations`,
  `feature.integrations.webhooks`,
  `feature.integrations.api_keys`,
  `feature.integrations.erp`.
- **Webhook Subscriptions** CRUD REST API:
  - `GET/POST/PUT/DELETE /api/v1/integrations/webhooks`
- **Webhook Events** dispatch + retry:
  - `GET/POST /api/v1/integrations/webhooks/{id}/events`
  - `POST /api/v1/integrations/webhooks/{id}/dispatch`
  - `POST /api/v1/integrations/webhooks/events/{eventId}/retry`
- **API Keys** CRUD + validation:
  - `GET/POST/DELETE /api/v1/integrations/api-keys`
  - `POST /api/v1/integrations/api-keys/validate`
- **ERP Export** stub endpoint:
  - `GET /api/v1/integrations/erp/export`
- **Payroll CSV Export**:
  - `GET /api/v1/integrations/payroll/export-csv`
- 3 entities: `WebhookSubscription`, `WebhookEvent`, `ApiKey`
  (employee-service).
- 3 repositories with standard + custom queries.
- `IntegrationService` with webhook dispatch (stub), API key
  hashing (SHA-256), ERP payload placeholder, payroll CSV generation.
- `IntegrationController` with 15 endpoints, all role-guarded.
- Gateway route `integrations` → `employee-service`.
- Frontend: `integrationApi` in `api.ts` (webhooks, apiKeys,
  erp, payroll sub-objects).
- Frontend: `useIntegrations.ts` hooks — `useWebhooks`,
  `useWebhookEvents`, `useApiKeys`, `useErpExport`,
  `usePayrollExport`.
- Frontend: `IntegrationsPage` with 4 tabs (Webhooks, API Keys,
  ERP, Payroll Export).
- Route `/integrations` registered in App.tsx.
- Nav item "Integrations" in DashboardLayout.
- Documentation: `docs/integrations.md`.

### Decisions
- Webhook dispatch is a stub (instant DELIVERED status); real HTTP
  POST deferred to production hardening.
- API keys are SHA-256 hashed; raw key shown only on creation.
  `key_prefix` (8 chars) stored in clear for identification.
- ERP export returns a JSON placeholder; actual integration
  requires custom SAP/Oracle/Tally mapping.
- Payroll CSV is a minimal stub; real data would cross-service
  query PayrollRun.

### Rollback
- Run `V2_11__integrations_rollback.sql`.
- Remove entity classes, repos, service, controller from
  employee-service.
- Remove gateway route `integrations`.
- Remove frontend files: `useIntegrations.ts`,
  `IntegrationsPage.tsx`.
- Remove `integrationApi` from `api.ts`.

---

## [3.8.0] – 2026-06-08 — Phase 3.8 SSO & MFA

### Added
- New database tables (`V2_12__sso_mfa.sql`):
  `sso_providers`, `user_mfa`. All `IF NOT EXISTS`; idempotent.
- 6 feature flags: `feature.sso`, `feature.sso.saml`,
  `feature.sso.oidc`, `feature.mfa`, `feature.mfa.totp`,
  `feature.mfa.backup`.
- **SSO Providers** CRUD REST API:
  - `GET/POST/PUT/DELETE /api/v1/auth/sso/providers`
  - `GET /api/v1/auth/sso/resolve?email=`
- **MFA** TOTP 2FA endpoints:
  - `GET /api/v1/auth/sso/mfa/status`
  - `POST /api/v1/auth/sso/mfa/enable`
  - `POST /api/v1/auth/sso/mfa/verify`
  - `POST /api/v1/auth/sso/mfa/disable`
  - `POST /api/v1/auth/sso/mfa/validate`
  - `GET /api/v1/auth/sso/mfa/totp-uri`
- 2 entities: `SsoProvider`, `UserMfa` (auth-service).
- 2 repositories with domain/lookup queries.
- `SsoMfaService` with TOTP secret generation, backup codes,
  time-based validation (SHA-256 stub), lockout logic.
- `SsoMfaController` with 12 endpoints, role-guarded.
- Gateway route `sso-mfa` → `auth-service`.
- Frontend: `ssoMfaApi` in `api.ts` (sso + mfa sub-objects).
- Frontend: `useSsoMfa.ts` hooks — `useSsoProviders`, `useMfaStatus`.
- Frontend: `SsoMfaPage` with 2 tabs (SSO Providers, MFA).
- Route `/sso-mfa` registered in App.tsx.
- Nav item "SSO & MFA" in DashboardLayout.
- i18n keys (EN + AR).
- Documentation: `docs/sso-mfa.md`.

### Decisions
- TOTP verification is a stub (accepts "123456" or SHA-256-based
  time codes). Real RFC 6238 TOTP requires a library in production.
- SSO resolve uses email domain matching only. Real SAML/OIDC
  redirect flow deferred to production hardening.
- Backup codes are 8× `XXXX-XXXX` format, stored comma-separated.
- MFA lockout: 5 failed attempts → 15-minute lock.
- No real IdP integration; configuration + validation stubs only.

### Rollback
- Run `V2_12__sso_mfa_rollback.sql`.
- Remove entity classes, repos, service, controller from
  auth-service.
- Remove gateway route `sso-mfa`.
- Remove frontend files: `useSsoMfa.ts`, `SsoMfaPage.tsx`.
- Remove `ssoMfaApi` from `api.ts`.

---

## [3.9.0] – 2026-06-08 — Phase 3.9 Mobile / PWA

### Added
- PWA manifest (`public/manifest.json`):
  name, short_name, display standalone, theme/background colors,
  icon references (192/512), shortcuts (Dashboard, Attendance, Leave,
  Inbox).
- Service worker (`public/sw.js`):
  - Install: pre-caches static assets.
  - Fetch: network-first for `/api/*`, cache-first for static.
  - Activate: cleans old caches.
  - Push notification handler (stub).
  - Cache versioning (`uhr-static-v1`, `uhr-api-v1`).
- Service worker registration in `src/main.tsx`.
- HTML meta tags in `index.html`:
  - `viewport` with `viewport-fit=cover`, `maximum-scale=5`.
  - `theme-color`, `apple-mobile-web-app-capable`,
    `mobile-web-app-capable`, `msapplication-TileColor`.
  - `apple-touch-icon`, manifest link, favicon.
- SVG placeholder icons (`public/icons/icon-192.svg`,
  `public/icons/icon-512.svg`).
- Responsive CSS utilities in `src/index.css`:
  - 768px breakpoint: single-column grids, stacked layouts,
    scrollable tables, wrapped actions.
  - 480px breakpoint: single-column stats, compact tabs.
  - Touch targets: 44px minimum on coarse pointers.
  - Safe area padding for notched phones.
- Documentation: `docs/mobile-pwa.md`.

### Decisions
- Service worker uses cache versioning; bump `CACHE_NAME` to
  invalidate old caches in production.
- API cache is network-first with cache fallback (stale data
  acceptable offline).
- Icons are SVG placeholders; replace with real PNGs for production.
- Push notification backend not implemented; handler wired only.
- `viewport-fit=cover` enables full-bleed on notched phones.
- Max scale 5 allows pinch zoom while preventing over-zoom.

### Rollback
- Remove `public/manifest.json`, `public/sw.js`, `public/icons/`.
- Remove SW registration from `src/main.tsx`.
- Remove PWA meta tags from `index.html`.
- Remove responsive CSS additions from `src/index.css`.

---

## [3.10.0] – 2026-06-08 — Phase 3.10 Advanced Reporting

### Added
- New database tables (`V2_13__advanced_reporting.sql`):
  `report_templates`, `scheduled_reports`, `report_runs`.
  All `IF NOT EXISTS`; idempotent.
- 4 feature flags: `feature.reports.advanced`,
  `feature.reports.scheduled`, `feature.reports.export.csv`,
  `feature.reports.export.pdf`.
- **Report Templates** CRUD REST API:
  - `GET/POST/PUT/DELETE /api/v1/reports/templates`
  - `POST /api/v1/reports/templates/{id}/run`
  - `GET /api/v1/reports/templates/{id}/runs`
- **CSV/PDF Export** endpoints:
  - `GET /api/v1/reports/export/csv`
  - `GET /api/v1/reports/export/pdf`
- **Scheduled Reports** CRUD REST API:
  - `GET/POST/PUT/DELETE /api/v1/reports/scheduled`
- **Report Runs** history endpoint:
  - `GET /api/v1/reports/runs`
- 3 entities: `ReportTemplate`, `ScheduledReport`, `ReportRun`
  (analytics-service).
- 3 repositories with company/template/status queries.
- `AdvancedReportingService` with template CRUD, report execution
  (CSV stub per data source), PDF text stub, scheduling config,
  run history tracking.
- Extended `ReportController` with 18 new endpoints (templates,
  export, scheduled, runs).
- Gateway route for analytics already exists.
- Frontend: `advancedReportingApi` in `api.ts` (templates, export,
  scheduled, runs sub-objects).
- Frontend: `useAdvancedReporting.ts` hooks —
  `useReportTemplates`, `useReportRuns`, `useScheduledReports`,
  `useReportExport`.
- Frontend: `AdvancedReportingPage` with 4 tabs (Templates,
  Scheduled, Run History, Builder).
- Route `/advanced-reports` registered in App.tsx.
- Nav item "Advanced Reports" in DashboardLayout.
- i18n keys (EN + AR).
- Documentation: `docs/advanced-reporting.md`.

### Decisions
- CSV export is a stub — hardcoded data per data source. Real
  implementation queries each service via RestTemplate.
- PDF export is a text stub — requires iText/Flying Saucer in
  production.
- Scheduling is config-only — `next_run_at` computed but no
  scheduler job. Real scheduling requires @Scheduled or Quartz.
- Filters stored as JSONB strings, not parsed by service. Real
  implementation builds SQL/REST queries from filter objects.
- Report runs track full audit trail (status, rows, file, timing,
  error).

### Rollback
- Run `V2_13__advanced_reporting_rollback.sql`.
- Remove entity classes, repos, service, controller extensions
  from analytics-service.
- Remove frontend files: `useAdvancedReporting.ts`,
  `AdvancedReportingPage.tsx`.
- Remove `advancedReportingApi` from `api.ts`.

---

## [3.11.0] – 2026-06-08 — Phase 3.11 Backup & Restore

### Added
- Backup scripts (`scripts/`):
  - `backup.sh` — pg_dump with gzip, retention cleanup.
  - `restore.sh` — drop + recreate + pg_restore with confirmation.
  - `backup-list.sh` — list backups with size/date.
  - `docker-backup.sh` — pg_dump inside Docker container.
  - `docker-restore.sh` — restore inside Docker container.
  - `backup-config.env` — configurable host/port/user/db/retention.
- Docker Compose override (`docker-compose.backup.yml`):
  - `backup-cron` service — Alpine + crond, daily at 02:00 UTC.
  - Retention cleanup on each backup run.
- Backup format: pg_dump custom format, gzip compressed.
- Filename pattern: `uhr_<db>_<YYYYMMDD_HHMMSS>.sql.gz`.
- Documentation: `docs/backup-restore.md`.

### Decisions
- Custom format over plain SQL — smaller files, selective restore.
- Gzip compression — ~70% size reduction.
- No owner/privilege restore — portability across environments.
- Docker scripts use `docker exec` — no host pg_dump needed.
- Cron in Docker — lightweight Alpine container for scheduling.
- Retention default 30 days, configurable via env var.

### Rollback
- Remove `scripts/` directory.
- Remove `docker-compose.backup.yml`.
- Remove `docs/backup-restore.md`.

---

## [4.0.0] – 2026-06-08 — Phase 4 Security, Monitoring & Advanced Features

### Added
- **HTTPS/TLS** (`scripts/generate-certs.sh`, `docker-compose.tls.yml`):
  - Self-signed certificate generation for dev.
  - Gateway serves on `https://localhost:8443` when `SSL_ENABLED=true`.
  - PostgreSQL SSL support via TLS override.
- **Encryption at Rest** (`V3_1__encryption_at_rest.sql`):
  - Encrypted columns for 8 PII fields (SSN, passport, national ID, personal email, mobile, DOB, blood group, marital status).
  - `encryption_keys` table for key management.
  - `encryption_audit_log` for crypto operation tracking.
  - `EncryptionService` (employee-service) with AES-256-CBC.
  - Feature flags: `feature.security.encryption`, `feature.security.encryption.audit`.
- **Secrets Management** (`.env.example`):
  - Template for all environment variables.
  - Production guidance for Vault/KMS.
- **Prometheus Monitoring** (`docker-compose.monitoring.yml`, `config/prometheus.yml`):
  - Prometheus + Grafana Docker Compose overlay.
  - Spring Boot Actuator + Micrometer Prometheus on all 16 services.
  - Scrape config for all service endpoints.
  - Usage: `docker compose -f docker-compose.yml -f docker-compose.monitoring.yml up`.
- **Data Retention** (`V3_5__data_retention.sql`):
  - `data_retention_policies` + `data_retention_archive_log` tables.
  - 7 default retention policies (audit, login, notifications, surveys, reports, approvals).
  - `DataRetentionService` + `DataRetentionController` (`/api/v1/admin/retention/**`).
  - `DataRetentionPage.tsx` with policies + archive logs tabs.
  - Feature flags: `feature.retention.purge`, `feature.retention.archive`.
- **Succession Planning** (`V3_2__succession_planning.sql`):
  - `succession_plans` + `succession_candidates` + `succession_review_history` tables.
  - `SuccessionService` + `SuccessionController` (`/api/v1/succession/**`).
  - `SuccessionPage.tsx` with plans + candidates view.
  - Feature flags: `feature.succession.core`, `feature.succession.readiness`.
- **Engagement Surveys** (`V3_3__engagement_surveys.sql`):
  - `engagement_surveys` + `survey_questions` + `survey_responses` + `survey_answers` tables.
  - `EngagementService` + `EngagementController` (`/api/v1/engagement/**`).
  - `EngagementPage.tsx` with survey lifecycle management.
  - Feature flags: `feature.engagement.surveys`, `feature.engagement.pulse`.
- **Multi-Country Payroll** (`V3_4__multi_country_payroll.sql`):
  - `country_payroll_profiles` + `country_tax_rules` + `country_social_contributions` + `country_public_holidays` tables.
  - Seeded: UAE, USA, India.
  - `CountryPayrollService` + `CountryPayrollController` (`/api/v1/payroll/countries/**`).
  - `CountryPayrollPage.tsx` with country profile management.
  - Feature flags: `feature.payroll.multi_country`, `feature.payroll.tax_engine`.
- **AI Recommendations** (`V3_6__ai_recommendations.sql`):
  - `ai_recommendation_rules` + `ai_recommendation_logs` tables.
  - 5 seeded rules (absence, performance, flight risk, training, succession).
  - `AiRecommendationService` + `AiRecommendationController` (`/api/v1/ai/recommendations/**`).
  - `AiRecommendationsPage.tsx` with rules + recommendations view.
  - Feature flags: `feature.ai.recommendations`, `feature.ai.insights`.
- **Gateway Routes**: 5 new routes (succession, retention, engagement, AI, country-payroll).
- **Frontend**: 4 new hooks (`useSuccession`, `useEngagement`, `useAiRecommendations`, `useCountryPayroll`).
- **Frontend**: 5 new pages (Succession, Engagement, Data Retention, AI Recommendations, Country Payroll).
- **Frontend**: Nav items for all new modules.
- **i18n**: Full EN + AR translations for all Phase 4 modules.
- **Documentation**: `docs/phase4.md` comprehensive guide.

### Decisions
- Encrypted columns are additive — original plaintext columns preserved for backward compat.
- AES-256-CBC for encryption — widely supported, good balance of security/performance.
- pgcrypto already enabled in schema — used for encrypted column support.
- Prometheus/Grafana as monitoring stack — industry standard, free, extensible.
- Vault stub approach — production deployment should replace with real Vault.
- Rule-based AI — no ML dependencies; rules are configurable via DB.
- Multi-country seeded with UAE/USA/India as starter set.
- Succession planning includes readiness levels matching HR best practices.

### Rollback
- Run `V3_1__encryption_at_rest_rollback.sql` through `V3_6__ai_recommendations_rollback.sql`.
- Remove `docker-compose.tls.yml`, `docker-compose.monitoring.yml`, `config/`.
- Remove new frontend files: pages, hooks.
- Remove `docs/phase4.md`.
- Feature flags default OFF — toggle off to disable without rollback.

---

## [5.0.0] – 2026-06-08 — Phase 5 Production Hardening

### Added
- **Real TOTP (RFC 6238)** — Replaced SHA-256 stub with HMAC-SHA1 TOTP per RFC 4226/6238. Validates ±1 time window (90 seconds). Removed `"123456"` bypass code. Backup codes now persisted on use (single-use enforcement).
- **Real Webhook Dispatch** — `IntegrationService.dispatchWebhookEvent` now makes real HTTP POST with HMAC-SHA256 signature (`X-Uhr-Signature` header). Retry logic preserved. Response code and error messages captured.
- **Real Report Generation** — `ReportService` summary methods now return zero-value defaults with `"note": "Connect to X-service for live data"` instead of hardcoded mock numbers. Proper error handling via `safeCall`.
- **Scheduled Report Execution** — New `ScheduledReportService` with `@Scheduled(fixedDelay=60000)` that checks for due reports every 60 seconds. Executes via `AdvancedReportingService.runReport`. Computes next run from cron expression (daily/weekly/monthly/quarterly).
- **Compute Late Minutes Wired** — `AttendanceService.checkIn` now calls `AttendanceRulesService.computeLateMinutes` using the assigned shift's `startTime` and the `LatePolicy` grace period. Sets `isLate=true` and `lateMinutes` when late. New `late_minutes` column in `attendance_records` (`V3_7__attendance_late_minutes.sql`).
- **CustomFieldService Bug Fix** — `setBulkValues` fixed: removed incorrect `"%"` entityType query. Now correctly queries by `"EMPLOYEE"` entityType only.
- **Testing Log Populated** — `docs/testing_log.md` now has 48 test cases across all modules, Phase 0–5 test run entries, and a 15-item security testing matrix.

### Changed
- `SsoMfaService`: Replaced `verifyTotpStub` with real `verifyTotp` (RFC 6238). Added `generateTotpCode`, `base32Decode` helpers. `verifyBackupCode` now accepts `UserMfa` and persists updated codes.
- `IntegrationService`: Added `RestTemplate` dependency. `dispatchWebhookEvent` creates PENDING event, attempts delivery, updates status. `retryWebhookEvent` retries with real HTTP.
- `ReportService`: Removed hardcoded mock data from all summary/report methods. Falls back to zero-value defaults with connectivity note.
- `AttendanceService`: Added `AttendanceRulesService` dependency. `checkIn` now computes late minutes from shift + LatePolicy.
- `ScheduledReportRepository`: Added `findByIsActiveTrueAndNextRunAtBefore` query method.
- `schema.sql`: Added `late_minutes` column to `attendance_records`.

### Decisions
- HMAC-SHA1 for TOTP — standard per RFC 4226; no external library needed (uses `javax.crypto`).
- HMAC-SHA256 for webhook signatures — industry standard for webhook payload verification.
- `@Scheduled` with 60s delay — simple, no Quartz dependency; suitable for single-instance deployment.
- Zero-value defaults for reports — better UX than hardcoded mock data; live data when services are reachable.
- `late_minutes` as integer — stores exact minutes late; useful for payroll deductions and reporting.

### Rollback
- Run `V3_7__attendance_late_minutes_rollback.sql`.
- Revert `SsoMfaService`, `IntegrationService`, `ReportService`, `AttendanceService`, `CustomFieldService` to Phase 4 versions.
- Remove `ScheduledReportService.java`.

---

## [5.2.0] – 2026-06-08 — Phase 5.2 Expense Claims + Training Nominations + Security Verification + Vault

### Added
- **Expense Claim Workflow** (`V3_8__expense_claims.sql`):
  - `expense_claims` + `expense_claim_attachments` tables with full approval flow (DRAFT → PENDING → MANAGER_APPROVED → FINANCE_APPROVED → REIMBURSED).
  - `ExpenseClaimService` + `ExpenseClaimController` (`/api/v1/expense-claims/**`).
  - Gateway route, frontend API, hooks, `ExpenseClaimsPage.tsx` with tabs.
  - Feature flag: `feature.expense.claims`.
- **Training Nomination Workflow** (`V3_9__training_nominations_workflow.sql`):
  - `training_nominations` table with approval flow (NOMINATED → MANAGER_APPROVED → LND_APPROVED → ENROLLED → COMPLETED).
  - `TrainingNominationService` + `TrainingNominationController` (`/api/v1/training/nominations/**`).
  - Gateway route, frontend API, hooks, `TrainingNominationsPage.tsx` with tabs.
  - Feature flag: `feature.training.nominations`.
- **Webhook Signature Verification (S9)**: `POST /api/v1/integrations/webhooks/verify` endpoint with HMAC-SHA256 validation.
- **Encryption at Rest Verification (S10)**: `GET /api/v1/admin/encryption/verify` endpoint with round-trip encrypt/decrypt test.
- **HTTPS/TLS Verification (S11)**: `GET /api/v1/health/tls` endpoint reporting TLS configuration status.
- **HashiCorp Vault**: `docker-compose.vault.yml` + `config/vault-config.json` + `scripts/init-vault.sh` for real secrets management.
- **PNG Icons**: `scripts/generate-icons.sh` for generating PWA icons from SVG or ImageMagick.
- **Testing Log**: S9, S10, S11 security tests now have verification endpoints.

### Changed
- `IntegrationService`: Added `verifyWebhookSignature` method.
- `schema.sql`: Added V3_8 and V3_9 tables.
- `task.md`: Workflow list completed (Expense Claim, Training Nomination).

### Decisions
- Expense claims use 2-tier approval (Manager → Finance) matching real-world HR processes.
- Training nominations use 3-tier approval (Manager → L&D → Enrollment) for proper oversight.
- Vault uses file storage for dev; production should use Consul or Raft.
- PNG icon generation uses ImageMagick when available; manual fallback provided.
- Security verification endpoints are admin-only (`@PreAuthorize`).

### Rollback
- Run `V3_8__expense_claims_rollback.sql` and `V3_9__training_nominations_workflow_rollback.sql`.
- Remove Vault-related files: `docker-compose.vault.yml`, `config/vault-config.json`, `scripts/init-vault.sh`.
- Remove new controller/service/entity files for expense claims and training nominations.

---

## [5.1.0] – 2026-06-08 — Phase 5.9 PDF Generation, SAML Redirect, ERP Mapping

### Added
- **iText 8.0.2 PDF Generation** — Added `itext-core`, `kernel`, and `layout` dependencies to `analytics-service/pom.xml`. New `AdvancedReportingService.exportPdfBytes` method generates real PDFs with iText: parses CSV report data into an iText `Table`, adds header row with gray background, renders title/metadata/date/filters, returns `byte[]` via `ByteArrayOutputStream`. `exportPdf` now returns Base64-encoded PDF bytes.
- **SAML 2.0 AuthnRequest Builder** — New `services/auth-service/.../service/SamlService.java` generates SAML AuthnRequest redirect URLs per SAML 2.0 spec. Builds XML `AuthnRequest` with `samlp:AuthnRequest`, `saml:Issuer`, `samlp:NameIDPolicy`, Base64-encodes it, and appends `SAMLRequest` + optional `RelayState` query parameters to the IdP SSO URL. `validateSamlResponse` stub included for future OpenSAML integration.
- **ERP Field Mapping** — `IntegrationService.exportErpPayload` replaced with real SAP/Oracle-compatible field mapping structure. Returns JSON with 12 field mappings (`PERNR`, `VORNA`, `NACHN`, `BTRTL`, `PLANS`, `KOSTL`, `BEGDA`, `BETRG`, `BANKS`, `IBAN`, `SMTP_ADDR`, `TELNUMBER`) plus metadata (system, version, timestamp, status).

### Changed
- `AdvancedReportingService`: Added 10 iText imports (`PdfDocument`, `PdfWriter`, `PageSize`, `Document`, `Cell`, `Paragraph`, `Table`, `ColorConstants`, `ByteArrayOutputStream`, `ArrayList`, `List`). `exportPdf` now delegates to `exportPdfBytes` and returns Base64 encoding instead of a text stub.
- `IntegrationService`: `exportErpPayload` now returns a structured JSON payload with `LinkedHashMap` for field mappings instead of a flat stub string.
- `task.md`: Filled detailed task checklists for sections 5.2–5.15 (Employee & Organization through Infrastructure), Role and Permission Matrix, Workflow List, Suggested Database Entities, and API Modules. All placeholder text replaced with completed tables. Remaining Post-MVP Work updated to check off SAML, PDF, and ERP items.

### Files Changed
- `services/analytics-service/pom.xml` — Added 3 iText dependencies
- `services/analytics-service/src/main/java/com/uhr/analytics/service/AdvancedReportingService.java` — PDF generation with iText
- `services/auth-service/src/main/java/com/uhr/auth/service/SamlService.java` — New SAML AuthnRequest builder
- `services/employee-service/src/main/java/com/uhr/employee/service/IntegrationService.java` — SAP/Oracle ERP field mapping
- `task.md` — Filled 15 detailed checklist tables + 4 implementation tables + progress log

---

## [5.2.0] – 2026-06-08 — Phase 5 Training Nomination Workflow

### Added
- **Database Migration** (`V3_9__training_nominations_workflow.sql`):
  - `training_nominations` table with full approval workflow columns:
    `company_id`, `employee_id`, `program_id`, `nominated_by`,
    `nomination_date`, `status` (NOMINATED → MANAGER_APPROVED →
    LND_APPROVED → ENROLLED → COMPLETED / REJECTED / CANCELLED),
    `manager_id`, `manager_comments`, `manager_approved_at`,
    `lnd_id`, `lnd_comments`, `lnd_approved_at`,
    `enrollment_date`, `completion_date`, `score`, `certificate_url`.
  - Indexes on `company_id`, `employee_id`, `program_id`, `status`.
  - Feature flag `feature.training.nominations` (default OFF).
- **Backend** (`training-service`):
  - `TrainingNomination` entity (`@Entity` + `@Table` + `@Data`) with
    `@PrePersist`/`@PreUpdate` lifecycle hooks.
  - `TrainingNominationRepository` with 4 query methods:
    `findByEmployeeIdOrderByCreatedAtDesc`, `findByProgramIdOrderByCreatedAtDesc`,
    `findByCompanyIdAndStatus`, `findByManagerIdAndStatusOrderByCreatedAtDesc`.
  - `TrainingNominationService` with feature-flag gate (`@Value`),
    state-machine transitions: `create`, `managerApprove`, `lndApprove`,
    `enroll`, `complete`, `reject`, `cancel`, `delete`.
  - `TrainingNominationController` at `/api/v1/training/nominations/**`
    with 10 endpoints: list, get, create, manager-approve, lnd-approve,
    enroll, complete, reject, cancel, delete. Approval endpoints guarded
    by `@PreAuthorize` for SUPER_ADMIN, HR_ADMIN, HR_MANAGER, MANAGER roles.
- **API Gateway** (`application.yml`):
  - Route `training-nominations` → `lb://training-service` for
    `Path=/api/v1/training/nominations/**` (registered before the
    catch-all `training-service` route).
- **Frontend API** (`api.ts`):
  - `trainingNominationApi` with 10 methods: list, get, create,
    managerApprove, lndApprove, enroll, complete, reject, cancel, delete.
- **Frontend Hook** (`useTrainingNominations.ts`):
  - React hook with auto-fetch, error/loading states, and
    action methods that re-fetch on success.
- **Frontend Page** (`TrainingNominationsPage.tsx`):
  - Tabbed view (All / Pending / Enrolled / Completed) with
    status badges, date display, score display, and action buttons
    per status (Manager Approve, L&D Approve, Enroll, Mark Complete,
    Reject, Cancel).
- **Routing** (`App.tsx`):
  - `/training/nominations` route for `TrainingNominationsPage`.
- **Navigation** (`DashboardLayout.tsx`):
  - "Training Nominations" nav item under Talent group.
- **i18n** (`en.json`, `ar.json`):
  - `trainingNominations` keys: title, subtitle, status, approve,
    enroll, complete, reject, cancel.
- **Schema** (`schema.sql`):
  - `training_nominations` table + indexes + feature flag inline for
    fresh installs.
- **Rollback** (`V3_9__training_nominations_workflow_rollback.sql`):
  - Drops `training_nominations` and deletes the feature flag.

### Workflow States
NOMINATED → MANAGER_APPROVED → LND_APPROVED → ENROLLED → COMPLETED
Any state before COMPLETED can transition to REJECTED or CANCELLED.

### MVP boundary
- No email/Slack notifications on status change.
- No budget tracking integration.
- No automated certificate generation (URL stored only).
- No training program capacity limits.
- Manager/L&D IDs passed as query params (not from JWT context).

### Rollback
- Run `V3_9__training_nominations_workflow_rollback.sql`.
- Remove `/training/nominations` route + nav link.
- Remove `trainingNominationApi` from `api.ts`.
- Remove `useTrainingNominations.ts` and `TrainingNominationsPage.tsx`.
