# Self-Service Profile Update Requests (Phase 2.6)

## Scope
Employees can request changes to their personal info (phone, email,
address, etc.) without contacting HR. The request is captured as
`profile_update_requests`, routed to the employee's manager for
approval, and applied to the relevant employee record on approval.

## Data model
- `profile_update_requests(id, employee_id, field_name, field_path, old_value, new_value, reason, status, approver_id, approver_comments, approved_at, created_at, updated_at)`
- `field_path` is `EMPLOYEE` (e.g. `mobile`, `personalEmail`, `phone`)
  or `EMPLOYEE_CONTACT` (e.g. `addressLine1`, `city`, `country`).
- `status`: `PENDING` → `APPROVED` | `REJECTED` | `CANCELLED`.

## Backend
- Entity: `ProfileUpdateRequest`.
- Repo: `ProfileUpdateRequestRepository`.
- Service: `ProfileUpdateService` (submit / approve / reject / cancel +
  reflection-based field write into `Employee` / `EmployeeContactDetails`).
- Controller: `ProfileUpdateController` at `/api/v1/profile-updates/**`.
- Gateway route: `/api/v1/profile-updates/**` → `employee-service`.

## Endpoints
| Method | Path | Role |
|--------|------|------|
| GET    | `/api/v1/profile-updates/employee/{id}` | any authed |
| GET    | `/api/v1/profile-updates/approver/{id}?status=` | any authed |
| GET    | `/api/v1/profile-updates/pending` | HR_MANAGER / MANAGER / SUPER_ADMIN |
| POST   | `/api/v1/profile-updates` | any authed (employee) |
| POST   | `/api/v1/profile-updates/{id}/approve` | HR_MANAGER+ / MANAGER |
| POST   | `/api/v1/profile-updates/{id}/reject`  | HR_MANAGER+ / MANAGER |
| POST   | `/api/v1/profile-updates/{id}/cancel`  | any authed (only owner) |

## Field write
`ProfileUpdateService` uses reflection to write the new value into the
target entity. Approved changes are persisted in the same transaction
as the status update — there's no orphan-approval case.

## Frontend
- `pages/ess/ProfileUpdatesPage.tsx` — `/me/profile-updates`:
  - Table of my own requests with **Cancel** action for PENDING.
  - "+ New Request" modal: pick field, enter new value, reason.
- `pages/team/TeamProfileUpdatesPage.tsx` — `/team/profile-updates`:
  - Table of pending requests for the current approver.
  - **Review** modal: side-by-side old vs new + comments + Approve/Reject.
- Hooks: `hooks/useProfileUpdates.ts` (7 hooks).
- Routes registered in `App.tsx`; nav links in `DashboardLayout`.

## Feature flag
- `feature.ess.profile_update` (default true).

## Rollback
- Run `V2_4__profile_update_requests_rollback.sql`.
- Remove `/me/profile-updates` and `/team/profile-updates` routes + nav links.

## MVP boundary
- Reflection-based field write is brittle: any renamed entity field
  will silently break the apply. Future: switch to a typed
  `FieldUpdateHandler` registry per field name.
- No "bulk update" (one field per request).
- No file attachments (e.g. address proof). A future iteration can
  reuse the Phase 2.3 `documents` module for that.
