# ESS & MSS User Guide (Phase 1.6)

This guide covers the **Employee Self-Service (ESS)** and **Manager Self-Service (MSS)** flows shipped in Phase 1.6.

## ESS — Employee Self-Service

### Quick Reference

| Action | Page | Notes |
| --- | --- | --- |
| Apply for leave | `/me/leave` → **Apply for Leave** | Use **Check Eligibility** to dry-run policy before submit |
| Cancel pending leave | `/me/leave` | Only `PENDING` or `APPROVED` (future-dated) can be cancelled |
| Check in / out | `/me/attendance` | Records location + timestamp + device |
| Regularize a missed punch | `/me/attendance` → **Regularize** | Goes to your manager for approval |
| View approval status | `/me/approvals` | Click **View** to see history + comments |
| Add a comment | `/me/approvals` → **View** → comment box | Notifies the next approver |
| Read notifications | `/me/inbox` | Mark read / mark all read / delete |

### Apply-for-Leave Flow

```
[Pick dates]  →  [Check Eligibility]  →  [Submit]
                       │
                       └─▶ /leave/evaluate returns:
                           - eligible: true/false
                           - netDays (after weekends + holidays)
                           - willExceed (boolean)
                           - exceedBy (days)
```

The eligibility check is non-binding. Submitting without checking is allowed (the backend will run the same check and may reject the request if it breaches a hard rule like `negativeBalance` or `blackoutDate`).

### Regularization Flow

```
[Pick date + type]  →  [Enter corrected in/out]  →  [Reason]  →  [Submit]
                                                                  │
                                                                  ▼
                                                       approval-service
                                                       (workflowKey: ATTENDANCE_REGULARIZATION)
```

When approved, the underlying `Attendance` record is patched (or created) and `late` / `overtime` flags are recomputed. The employee sees the result in their `My Attendance` table within seconds of the next poll.

## MSS — Manager Self-Service

### Quick Reference

| Action | Page | Notes |
| --- | --- | --- |
| Approve / reject team request | `/team/approvals` | Filters by Leave / Regularization / Expense / Separation |
| Comment on a request | Click row → comment box | Same as ESS view |
| Delegate authority | `/team/approvals` → **Delegate Authority** | Date-bounded; revokable |
| See team attendance | Reports → Attendance tab | Filter by date range |
| See team leave | Reports → Leave tab | Aggregated by type |

### Delegation

A delegation is the formal transfer of approval rights. While active:
- Any new step assigned to `fromUserId` is auto-routed to `toUserId`.
- The original approver can still see the request in their "open" list (read-only).
- A delegation can be revoked at any time; in-flight requests resume their original owner.

Delegations are time-boxed (`startDate` ≤ today ≤ `endDate`). Outside the window the delegation is ignored.

### Reporting

The **Reports** page provides four tabs:

1. **Executive Summary** – KPI cards + bar charts.
2. **Employees** – headcount, new hires, exits, by department.
3. **Leave** – leave taken, balance burn, by type / by month.
4. **Attendance** – present / late / OT, by team / by individual.
5. **Audit** – audit log slice for the selected period.

The badge `Source: live | fallback` indicates whether the data was retrieved from upstream services or fell back to cached values (which happens when a service is down or unreachable).

## Permissions Matrix

| Capability | Employee | Manager | HR | Super Admin |
| --- | :---: | :---: | :---: | :---: |
| View own profile / leave / payslips | ✅ | ✅ | ✅ | ✅ |
| Apply / cancel own leave | ✅ | ✅ | ✅ | ✅ |
| Regularize own attendance | ✅ | ✅ | ✅ | ✅ |
| Approve team requests | – | ✅ | ✅ | ✅ |
| Delegate authority | – | ✅ | ✅ | ✅ |
| Configure leave policy | – | – | ✅ | ✅ |
| Configure workflow steps | – | – | ✅ | ✅ |
| View cross-module reports | – | ✅ | ✅ | ✅ |
| Toggle feature flags | – | – | – | ✅ |

## Troubleshooting

- **My leave apply returns `409 Balance exceeded`** — your `LEAVE_APPROVAL` workflow may have a custom rule. Check with HR.
- **Regularize "stuck" in PENDING** — your manager may have an active delegation; ask them or HR.
- **Inbox badge is wrong** — click **Mark All Read** or hard-refresh (`Ctrl+Shift+R`).
- **Reports show "Source: fallback"** — at least one upstream service is down; numbers are estimates, not live data.
