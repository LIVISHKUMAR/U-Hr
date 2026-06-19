# Approval Workflow Engine (Phase 1.5)

The `approval-service` is the central engine for all multi-step approvals (leave, regularization, expense, separation, performance, custom).

## Concepts

- **Workflow** (`approval_workflows`): a named definition with key (e.g. `LEAVE_APPROVAL`) and a list of ordered steps.
- **Step** (`approval_steps`): either a `ROLE` step (any user with role X) or a `USER` step (specific person).
- **Approval Request** (`approval_requests`): an instance pointing at an entity (`LEAVE`, `ATTENDANCE_REGULARIZATION`, etc.).
- **History** (`workflow_history`): immutable audit log of every state change / comment / delegation.
- **Delegation** (`approval_delegations`): temporary transfer of approval authority with date range.
- **Escalation** (`workflow_escalations`): SLA-based re-assignment to higher authority.

## State Machine

```
DRAFT ──▶ IN_PROGRESS ──▶ APPROVED
              │
              ├──▶ REJECTED
              │
              ├──▶ CANCELLED
              │
              └──▶ EXPIRED (SLA breach → escalated then expired)
```

A request is `APPROVED` only when **all** steps are `APPROVED`. If any step is `REJECTED` the whole request is `REJECTED`.

## Endpoints (v2 additions)

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/v1/approvals/open` | All non-terminal requests (HR/Admin) |
| GET | `/api/v1/approvals/by-entity/{type}/{id}` | Requests tied to an entity |
| GET | `/api/v1/approvals/{id}/history` | Full audit trail |
| GET | `/api/v1/approvals/{id}/comments` | Conversation thread |
| POST | `/api/v1/approvals/{id}/comments` | Add a comment |
| POST | `/api/v1/approvals/workflows/seed` | Insert the 4 default workflows (idempotent) |
| GET | `/api/v1/approvals/delegations` | List delegations (HR view) |
| GET | `/api/v1/approvals/delegations/delegate/{userId}` | Delegations to a user |
| POST | `/api/v1/approvals/delegations` | Create delegation |
| PUT | `/api/v1/approvals/delegations/{id}/revoke` | End a delegation early |

## Default Workflows (seed)

| Key | Steps |
| --- | --- |
| `LEAVE_APPROVAL` | Reporting Manager → HR |
| `ATTENDANCE_REGULARIZATION` | Reporting Manager |
| `EXPENSE_APPROVAL` | Reporting Manager → Finance |
| `SEPARATION_APPROVAL` | Reporting Manager → HR → Department Head |

Call `POST /api/v1/approvals/workflows/seed` once after first deploy to populate them.

## Delegation Semantics

A delegation `(fromUserId, toUserId, startDate, endDate, active)` causes steps that would normally land on `fromUserId` to be routed to `toUserId` while `active = true` and `now() BETWEEN startDate AND endDate`. Steps already assigned before the delegation start date are **not** re-routed.

## Escalation Semantics

Each `approval_step` has an `escalation_level` (0 = primary, 1 = first escalation, etc.). If the step remains in `PENDING` past the SLA window (`step.slaHours`, default 48), `WorkflowEscalationService.tick()` moves it to the next level's user/role. After the maximum level is exhausted, the request auto-`EXPIRES`.

## Integration Pattern

Downstream services (`leave-service`, `attendance-service`, `expense-service`, etc.) POST a small envelope to `/api/v1/approvals/submit`:

```json
{
  "requesterId": "EMP-001",
  "entityType": "LEAVE",
  "entityId": "uuid-of-leave",
  "workflowKey": "LEAVE_APPROVAL",
  "title": "CL 2 days: personal work",
  "priority": "NORMAL",
  "payload": { "reason": "...", "days": 2 }
}
```

The engine creates the `approval_request` + `approval_step` rows and returns the new `requestId`. Downstream services should store this `requestId` on their own entity so a webhook-style callback (or polling) can update the entity when the request is decided.

The `ApprovalClient` in `leave-service` is fail-soft: if the approval-service is unreachable, the leave is still saved as `PENDING` and an audit log entry is written. A scheduled reconciliation job (or manual re-submit) will replay the request.

## Feature Flags

| Code | Default | Effect |
| --- | --- | --- |
| `approval.escalation.enabled` | true | Run escalation tick |
| `approval.delegation.enabled` | true | Honour active delegations |
| `approval.workflow.seed.on.startup` | false | Auto-seed defaults at boot |

## Frontend

- `MyApprovalsPage` (ESS) – pending list, decide, history modal, comment thread.
- `TeamApprovalsPage` (MSS) – filterable team list, **Delegate Authority** modal, active delegations table.
- Approvers see all requests whose current step is assigned to them **or** to one of their roles.
