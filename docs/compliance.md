# Compliance Basics (Phase 2.7)

## Scope
GDPR-style data export and data-subject-request workflow, plus the
retention policy table that the Phase 2.3 document module reads.

## Data model
- `data_export_requests(requested_by, subject_employee_id, export_type, status, approver_id, approver_comments, storage_path, requested_at, decided_at, completed_at, expires_at)`
- `data_subject_requests(subject_employee_id, request_type [ACCESS|RECTIFICATION|ERASURE|RESTRICTION|PORTABILITY], description, status, fulfilled_at, fulfilled_by, notes, created_at, updated_at)`
- `retention_policies(company_id, name, category, retention_years, archive_after_years, is_active)` — added in V2_2 (Phase 2.3)

## Backend (`compliance-service`)
- Entities: `DataExportRequest`, `DataSubjectRequest`.
- Repos: `DataExportRequestRepository`, `DataSubjectRequestRepository`.
- Service: `ComplianceDataService` (submit / approve / reject exports, open / update DSR).
- Controller: `ComplianceDataController` at `/api/v1/compliance/data/**`.
- Gateway route: `/api/v1/compliance/data/**` → `compliance-service`.

## Endpoints
| Method | Path | Role |
|--------|------|------|
| GET    | `/api/v1/compliance/data/exports?status=` | HR_MANAGER+ |
| GET    | `/api/v1/compliance/data/exports/mine` | any authed |
| GET    | `/api/v1/compliance/data/exports/pending` | HR_MANAGER+ |
| POST   | `/api/v1/compliance/data/exports` | any authed |
| POST   | `/api/v1/compliance/data/exports/{id}/approve` | HR_MANAGER+ |
| POST   | `/api/v1/compliance/data/exports/{id}/reject`  | HR_MANAGER+ |
| GET    | `/api/v1/compliance/data/dsr?status=` | HR_MANAGER+ |
| GET    | `/api/v1/compliance/data/dsr/subject/{subjectId}` | any authed |
| POST   | `/api/v1/compliance/data/dsr` | any authed |
| POST   | `/api/v1/compliance/data/dsr/{id}/status` | HR_MANAGER+ |

## Approval side-effect
On `approveExport`, the controller sets `status=COMPLETED`, generates a
`local://exports/{id}.zip` placeholder path, and an `expires_at` of
`now + 7 days`. A follow-up phase can swap this for an actual zip job.

## Frontend
- `pages/admin/ComplianceDataPage.tsx` at `/admin/compliance-data`
  with **Data Exports** / **Data Subject Requests** tabs.
- Hooks: `hooks/useCompliance.ts` (8 hooks).
- Route registered in `App.tsx`; nav link in `DashboardLayout` "Admin" group.

## Feature flags
- `feature.compliance.export` (default true)
- `feature.compliance.dsr` (default true)
- `feature.compliance.retention` (default true)

## Rollback
- Run `V2_5__compliance_rollback.sql`.
- Remove `/admin/compliance-data` route + nav link.

## MVP boundary
- Export is a placeholder path (no actual zip generation).
- DSR state transitions are manual buttons (no email/portal workflow).
- Retention-policy enforcement (auto-purge of old records) is
  a follow-up — the table is in place but no scheduler reads it yet.
