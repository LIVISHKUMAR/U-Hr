# Configurable Leave Policy Engine (Phase 2.1)

## Scope
HR / Admin can configure **leave policies**, **holiday calendars**, **holidays**, and **policy assignments** without code changes. The frontend reuses the backend CRUD endpoints that already existed from Phase 1.4.

## Backend endpoints (reused from Phase 1.4 — `leave-service`)

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/v1/leave/policies` | List all leave policies |
| POST | `/api/v1/leave/policies` | Create a policy |
| PUT | `/api/v1/leave/policies/{id}` | Update a policy |
| DELETE | `/api/v1/leave/policies/{id}` | Soft delete (isActive=false) |
| GET | `/api/v1/leave/policy-assignments/employee/{id}` | All assignments for an employee |
| POST | `/api/v1/leave/policy-assignments` | Assign policy to employee/group |
| DELETE | `/api/v1/leave/policy-assignments/{id}` | Revoke assignment |
| GET | `/api/v1/leave/holidays` (year, calendarId) | Holidays for a year/calendar |
| POST | `/api/v1/leave/holidays` | Add holiday |
| GET | `/api/v1/leave/holidays/calendars` | List calendars |
| POST | `/api/v1/leave/holidays/calendars` | Create calendar |
| GET | `/api/v1/leave/accrual/{employeeId}` | Accrual ledger for employee |
| POST | `/api/v1/leave/evaluate` | Dry-run policy check |

## Frontend

- Page: `packages/web/src/pages/admin/LeavePoliciesPage.tsx`
- Three tabs: **Policies** / **Holidays** / **Calendars**
- Each tab has a list table (read from API) and a "New…" modal that calls the POST endpoint
- Falls back to local demo data when API is empty / unavailable (so the UI still renders in dev)
- Route: `/admin/leave-policies` — added to `App.tsx` and `DashboardLayout` "Admin" group

## LeavePolicy data shape
```ts
{
  id: UUID,
  name: string,                  // "Standard HR Policy"
  description: string,
  annualEntitlement: number,     // total days per year
  accrualMethod: 'YEARLY'|'MONTHLY'|'QUARTERLY'|'FIXED',
  leaveTypeId: string,           // CL / SL / EL / LWP
  maxCarryForward?: number,
  minDaysPerRequest?: number,
  maxDaysPerRequest?: number,
  advanceNoticeDays?: number,
  isActive: boolean,
}
```

## Holiday data shape
```ts
{
  id: UUID,
  name: string,
  date: 'YYYY-MM-DD',
  holidayType: 'NATIONAL'|'FESTIVAL'|'REGIONAL'|'COMPANY',
  isOptional: boolean,
  calendarId: UUID,
}
```

## How to use
1. Sign in as `HR_ADMIN` or `SUPER_ADMIN`
2. Sidebar → **Admin → Leave Policies**
3. Add a holiday calendar, then add holidays to it
4. Create leave policies
5. Assign policies to employees (use the **My Leave** page's "Show Policy" sidebar to verify)

## Feature flags
- `feature.leave.v2` (true) — new endpoints active
- `feature.leave.holidays` (true) — holiday endpoints active

## Rollback
1. Revert `V1_4__leave_attendance_v2.sql` (drops `leave_policies`, `leave_policy_assignments`, `leave_accrual_ledger`, `holiday_calendars`, `holidays`)
2. Set both flags to `false`
3. Hide the "Leave Policies" admin link via the feature-flags page

## Manual tests
- See `docs/testing_log.md` → Tests 10, 11, 19.
