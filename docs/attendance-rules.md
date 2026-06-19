# Attendance Rules Engine (Phase 2.2)

## Scope
Configurable shifts, per-employee shift assignments, overtime rules, and
late-coming policies — all CRUD-managed from the admin UI.

## Backend
- `attendance-service` (extends existing service; no new microservice).
- New entities: `ShiftAssignment`, `OvertimeRule`, `LatePolicy`.
- New repos: `ShiftAssignmentRepository`, `OvertimeRuleRepository`, `LatePolicyRepository`.
- New service: `AttendanceRulesService`.
- New controller: `AttendanceRulesController` mounted at `/api/v1/attendance/rules`.
- `computeLateMinutes(companyId, shiftStart, checkIn)` helper used by
  `AttendanceService.checkIn` (and exposed via `/preview-late` for UI).
- All new endpoints gated by `feature.attendance.shifts` / `feature.attendance.overtime` / `feature.attendance.geo_fence`.

## Endpoints
| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/v1/attendance/rules/shifts` | List shifts |
| POST | `/api/v1/attendance/rules/shifts` | Create shift |
| PUT | `/api/v1/attendance/rules/shifts/{id}` | Update |
| DELETE | `/api/v1/attendance/rules/shifts/{id}` | Soft-delete (isActive=false) |
| GET | `/api/v1/attendance/rules/shift-assignments/employee/{id}` | List assignments for employee |
| POST | `/api/v1/attendance/rules/shift-assignments` | Assign shift (auto-closes open-ended prior) |
| DELETE | `/api/v1/attendance/rules/shift-assignments/{id}` | Revoke |
| GET | `/api/v1/attendance/rules/overtime` | List OT rules |
| POST/PUT/DELETE | `/overtime[/{id}]` | CRUD |
| GET | `/api/v1/attendance/rules/late-policies` | List late policies |
| POST/PUT/DELETE | `/late-policies[/{id}]` | CRUD |
| POST | `/api/v1/attendance/rules/preview-late` | Dry-run late calculation |

## Frontend
- `packages/web/src/pages/admin/AttendanceRulesPage.tsx` — 5 tabs:
  Shifts / Assign Shift / Overtime / Late Policies / Preview Late
- Hooks: `useShifts`, `useCreateShift`, `useUpdateShift`, `useDeleteShift`,
  `useShiftAssignments`, `useAssignShift`, `useRevokeAssignment`,
  `useOvertimeRules`, `useCreateOvertime`, `useUpdateOvertime`, `useDeleteOvertime`,
  `useLatePolicies`, `useCreateLatePolicy`, `useUpdateLatePolicy`, `useDeleteLatePolicy`,
  `usePreviewLate`
- Route: `/admin/attendance-rules` — Admin nav group.

## Migration
`database/migrations/V2_1__attendance_rules.sql` (+ rollback):
- `shift_assignments(employee_id, shift_id, effective_from/to, reason, created_by)`
- `overtime_rules(company_id, name, rule_type [FLAT_RATE|MULTIPLIER|COMBO], flat_rate_per_hr, multiplier, daily_cap_minutes, weekly_cap_minutes, requires_approval, is_active)`
- `late_policies(company_id, name, grace_minutes, penalty_per_occurrence, max_occurrences_per_month, is_active)`
- (stub) `geo_fence_zones` — read-only table for Phase 2.2 MVP, will be wired into
  `AttendanceService.checkIn` in a later phase.

## Feature flags
- `feature.attendance.shifts` (default true)
- `feature.attendance.overtime` (default true)
- `feature.attendance.geo_fence` (default true — stub only)

## Rollback
Run `V2_1__attendance_rules_rollback.sql` and remove the
`/admin/attendance-rules` route from `App.tsx`.

## MVP boundary
- No scheduler/cron for nightly OT recalculation.
- No email/push notification on late punch.
- `geo_fence_zones` is a table only; check-in distance check is not yet wired.
- Late-penalty is *reported* via API but not yet deducted from payroll (Phase 2.7+).
