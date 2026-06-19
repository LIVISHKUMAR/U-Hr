# Leave & Attendance Module (Phase 1.4)

This module extends the UHR HRIS `leave-service` and `attendance-service` with HR-grade features: policy-driven leave, holiday calendars, accruals, attendance regularizations, and cross-cutting reports.

## Architecture

```
┌──────────────────────┐     submit    ┌────────────────────┐
│  web ESS (MyLeave)   │ ─────────────▶│  leave-service     │
│  web MSS (Reports)   │               │  LeaveService      │
└──────────────────────┘               │  ↓ policy eval     │
                                        │  LeavePolicyService│
┌──────────────────────┐     apply     │  AccrualService    │
│  web ESS (MyAtten.)  │ ─────────────▶│  HolidayService    │
│  Regularize button   │               │  ↓ ApprovalClient  │
└──────────────────────┘               └──────────┬─────────┘
                                                  │ HTTP
                                                  ▼
                                        ┌────────────────────┐
                                        │  approval-service  │
                                        │  ApprovalService   │
                                        └────────────────────┘
```

## Database (V1_4__leave_attendance_v2.sql)

| Table | Purpose |
| --- | --- |
| `holiday_calendars` | Named calendar (e.g. "India 2026", "US Federal") |
| `holidays` | Calendar entries: date, name, optional recurrence |
| `leave_policies` | Annual quota, accrual type, carry-forward rules, applicable leave types |
| `leave_policy_assignments` | Per-employee (or per-group) policy bindings with effective date range |
| `leave_accrual_ledger` | Append-only accrual events (granted / taken / adjusted) |
| `attendance_regularizations` | Missed punch / wrong time correction requests with approval linkage |

All migrations are additive + idempotent (`IF NOT EXISTS`, `ON CONFLICT DO NOTHING`).

## Endpoints

### leave-service (v2 additions)
- `GET /api/v1/leave/holiday-calendars` – list calendars
- `GET /api/v1/leave/holidays?year=2026` – holidays for a year/calendar
- `POST /api/v1/leave/holidays` – create holiday
- `GET /api/v1/leave/policies` – list leave policies
- `POST /api/v1/leave/policies` – create policy
- `GET /api/v1/leave/policy-assignments/employee/{id}` – policy bound to a person
- `GET /api/v1/leave/accrual/{employeeId}` – current accrual state
- `POST /api/v1/leave/accrual/{employeeId}/run` – trigger monthly accrual job
- `GET /api/v1/leave/balances/{employeeId}?year=2026` – per-type balance summary
- `POST /api/v1/leave/evaluate` – dry-run policy check before submission
- `GET /api/v1/leave/reports/employee/{id}?from=&to=` – employee leave report
- `GET /api/v1/leave/reports/team/{managerId}` – team report

### attendance-service (v2 additions)
- `GET /api/v1/attendance/regularizations` – all (HR/Admin)
- `GET /api/v1/attendance/regularizations/employee/{id}` – own
- `POST /api/v1/attendance/regularizations` – submit a new request
- `PUT /api/v1/attendance/regularizations/{id}/approve` – manager/HR approves
- `PUT /api/v1/attendance/regularizations/{id}/reject` – manager/HR rejects
- `GET /api/v1/attendance/reports/employee/{id}` – present / late / OT / hours
- `GET /api/v1/attendance/reports/team/{managerId}` – team-wide
- `GET /api/v1/attendance/reports/late?from=&to=` – late-comers report

## Key Behaviors

### Policy-Driven Leave
1. `LeaveService.apply()` resolves the effective policy for the employee.
2. `LeavePolicyService.evaluate()` checks: annual quota, carry-forward, sandwich rule, notice period, blackout dates, holiday overlap, weekend rule.
3. The accrual ledger is reserved (`pending → reserved`) inside the same transaction to prevent race conditions.
4. The request is then POSTed to `approval-service` via `ApprovalClient` (fail-soft: if approval is unreachable, the request is saved as `PENDING` and a retry job will pick it up).
5. On `APPROVED` callback, the reserved balance becomes consumed. On `REJECTED`/`CANCELLED`, it is released.

### Attendance Regularization
1. Employee submits correction with `attendanceDate`, `regularizationType` (MISSED_CHECK_IN / MISSED_CHECK_OUT / WRONG_TIME / FORGOT_PUNCH), corrected times, and reason.
2. Approval submitted to `approval-service` using the `ATTENDANCE_REGULARIZATION` workflow.
3. On approval, `RegularizationService.applyLateCheck` updates the underlying `Attendance` record (or creates one) and recomputes late/OT flags.

### Accrual
- `AccrualService.runMonthlyAccrual()` is idempotent: a `leave_accrual_ledger` row with `(employeeId, leaveType, periodStart, 'GRANTED')` is unique. Re-running for the same month is a no-op.
- Accrual strategy is configured per policy: `MONTHLY` (default), `QUARTERLY`, `YEARLY`, or `UPFRONT`.

## Feature Flags

| Code | Default | Effect |
| --- | --- | --- |
| `leave.policy.eval.enabled` | true | Run policy evaluation before save |
| `leave.accrual.monthly.cron` | `0 0 1 1 * ?` | Cron for monthly accrual job |
| `leave.integration.approval` | true | Call approval-service on submit |
| `attendance.regularization.enabled` | true | Allow regularize API |
| `attendance.lateCheck.enabled` | true | Apply late flag on check-in |

## Frontend

- `MyLeavePage` – balance cards, holiday sidebar, policy info, apply modal with **Check Eligibility** (uses `/leave/evaluate`).
- `MyAttendancePage` – check-in/out, regularization request modal, recent regularizations table.
- `LeavePage` / `AttendancePage` (HR view) – unchanged structure; data flows from the same hooks.

## Sample Data

The migration seeds one calendar (India 2026) with Republic Day, Independence Day, Gandhi Jayanti, Diwali, Christmas, plus a default "Standard HR" policy (12 CL / 12 SL / 24 EL) and an assignment for `EMP-001`.
