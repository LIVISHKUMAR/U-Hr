# Notifications, Reports & Self-Service (Phase 1.6)

## Notifications (`notification-service`)

Two delivery channels share the same `Notification` envelope:

1. **Email** – SMTP via `JavaMailSender` (existing).
2. **In-app** – persisted in `in_app_notifications` and surfaced via the `/me/inbox` page and a header bell icon (Phase 1.6 addition).

### In-App Endpoints

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/v1/notifications/in-app/user/{userId}` | List (paginated, sorted by createdAt desc) |
| GET | `/api/v1/notifications/in-app/user/{userId}/unread` | Unread only |
| GET | `/api/v1/notifications/in-app/user/{userId}/unread/count` | Just the count (for header badge) |
| POST | `/api/v1/notifications/in-app` | Create (internal use by other services) |
| PUT | `/api/v1/notifications/in-app/{id}/read` | Mark one read |
| PUT | `/api/v1/notifications/in-app/user/{userId}/read-all` | Bulk read |
| DELETE | `/api/v1/notifications/in-app/{id}` | Delete |

### Categories

`category` is a free string; the convention is:
- `APPROVAL_REQUESTED` – a new approval was assigned to you
- `APPROVAL_DECIDED` – your request was approved/rejected
- `LEAVE` – leave-related (balance low, holiday reminder)
- `ATTENDANCE` – regularization result
- `PAYROLL` – payslip ready
- `SYSTEM` – feature flag changes, version updates

### Polling

The frontend `useInAppNotifications` hook polls every 30s. For real-time, future versions can swap to SSE/WebSocket without API change.

## Reports (`analytics-service`)

The `ReportService` aggregates from the other services via `RestTemplate`. It returns a small, well-typed envelope that the UI can render without further joins.

```json
{
  "source": "live",
  "employees": { "total": 412, "byDepartment": [...] },
  "leave": { "onLeaveToday": 17, "byType": [...] },
  "attendance": { "presentToday": 388, "byStatus": [...] },
  "approvals": { "open": 23, "overdue": 4 }
}
```

If any upstream is unreachable, the field carries `"source": "fallback"` and deterministic mock numbers so the UI never breaks.

### Endpoints

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/v1/reports/summary` | Cross-module KPIs |
| GET | `/api/v1/reports/definitions` | Saved report definitions |
| GET | `/api/v1/reports/employees?from=&to=` | Headcount, hires, exits |
| GET | `/api/v1/reports/leave?from=&to=` | Leave taken, balance burn |
| GET | `/api/v1/reports/attendance?from=&to=` | Present/absent/late/OT |
| GET | `/api/v1/reports/audit?from=&to=` | Audit log slice |

## Self-Service (ESS)

| Page | Path | Purpose |
| --- | --- | --- |
| My Profile | `/me` | Personal info, documents |
| My Attendance | `/me/attendance` | Check-in/out, regularize |
| My Leave | `/me/leave` | Balances, apply, history, holidays |
| My Payslips | `/me/payslips` | Download, YTD totals |
| My Approvals | `/me/approvals` | Pending actions + my requests |
| Inbox | `/me/inbox` | In-app notifications |

The employee-facing pages fall back to local mock data when the backend is unreachable, so demos and offline development remain functional.

## Manager Self-Service (MSS)

| Page | Path | Purpose |
| --- | --- | --- |
| Team Approvals | `/team/approvals` | Pending requests from direct reports, delegation UI |
| Reports | `/reports` | Cross-module reports with date filter |

Access to MSS pages is enforced by both:
1. The UI conditionally renders the nav link based on `useAuthStore().user.roles` containing `MANAGER` / `HR` / `SUPER_ADMIN`.
2. The gateway route forwards to the relevant service which enforces role-based security.

## Feature Flags (Phase 1.6 adds)

| Code | Default | Effect |
| --- | --- | --- |
| `notification.inApp.enabled` | true | Persist in-app rows |
| `notification.email.enabled` | true | Send emails |
| `analytics.reports.crossService` | true | Call other services; else return cached/fallback |
| `ess.allowSelfApply.leave` | true | Allow ESS leave apply |
| `ess.allowSelfRegularize.attendance` | true | Allow ESS regularize |
| `mss.allowDelegate.approvals` | true | Allow MSS delegation create |
