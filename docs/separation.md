# Separation & Offboarding Module

## Overview
End-to-end employee separation lifecycle: initiation, approval, department-wise clearance, exit interviews, and final settlement (FnF).

## Tables
- **separations** — separation records (employee, company, type, reason, notice period, last working day, status).
- **clearance_items** — per-department clearance tasks (department, task, completed flag, completed by/at).
- **exit_interviews** — exit interview responses (separation, responses JSON, overall feedback, conductor).
- **final_settlements** — FnF calculation (notice days, encashment, gratuity, PF, bonus, deductions, net amount, status).

## Separation Types
`RESIGNATION`, `TERMINATION`, `RETIREMENT`, `END_OF_CONTRACT`

## Separation Statuses
`PENDING → APPROVED → CLEARED → COMPLETED` (or `REJECTED`)

## FnF Statuses
`DRAFT → CALCULATED → APPROVED → PAID`

## REST Endpoints

### Separation Records
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/separation/requests?companyId=` | List all |
| GET | `/api/v1/separation/requests/{id}` | Get by ID |
| POST | `/api/v1/separation/requests` | Initiate separation |
| PUT | `/api/v1/separation/requests/{id}` | Update |
| PUT | `/api/v1/separation/requests/{id}/status` | Update status |
| DELETE | `/api/v1/separation/requests/{id}` | Delete |
| GET | `/api/v1/separation/stats?companyId=` | Dashboard stats |

### Clearance
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/separation/clearance?separationId=` | List clearance items |
| POST | `/api/v1/separation/clearance` | Add clearance item |
| PUT | `/api/v1/separation/clearance/{itemId}` | Update clearance item |
| PUT | `/api/v1/separation/clearance/{itemId}/complete` | Mark completed |
| DELETE | `/api/v1/separation/clearance/{itemId}` | Delete item |

### Exit Interviews
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/separation/exit-interviews?separationId=` | List interviews |
| POST | `/api/v1/separation/exit-interviews` | Conduct interview |

### Final Settlement
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/separation/fnf/{separationId}` | Get FnF |
| POST | `/api/v1/separation/fnf/{separationId}/calculate` | Calculate |
| PUT | `/api/v1/separation/fnf/{fnfId}/approve` | Approve |
| PUT | `/api/v1/separation/fnf/{fnfId}/pay` | Mark paid |

## Feature Flags
| Flag | Default | Purpose |
|------|---------|---------|
| `feature.separation` | `true` | Enables all separation endpoints |
| `feature.separation.fnf` | `true` | Enables final settlement |
| `feature.separation.clearance` | `true` | Enables clearance checklist |
| `feature.separation.exit_interview` | `true` | Enables exit interviews |

## Frontend Pages
- `/separation` — 4 tabs: Requests, Clearance, Exit Interviews, Final Settlement. Stats cards (7 KPIs). Detail view with clearance checklist + exit interviews + FnF calculation.
- Hooks: `useSeparation.ts` — 18 hooks (requests, clearance, exit interviews, FnF).

## Default Clearance Items
On separation creation, 9 default clearance tasks are auto-created across HR, IT, Finance, and Admin departments.

## MVP Boundaries
- FnF calculation is a stub (formula uses notice period days × flat rate).
- No actual payroll integration for FnF disbursement.
- No email notifications.
- Exit interview is a simple text field (no structured questionnaire).
- Clearance is manual (no automated department escalation).

## Rollback
Run `V2_8__separation_enhancements_rollback.sql`.
Remove `/separation` route + nav link.
