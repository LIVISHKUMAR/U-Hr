# Onboarding Module

## Overview
Full employee onboarding lifecycle: records, task checklists, document verification, configurable task templates, and stage-based progression.

## Tables
- **onboarding_records** — per-employee onboarding record (employee, company, stage, joining date, employment type, location, manager, buddy, status flags).
- **onboarding_tasks** — individual onboarding tasks (task name, assigned to, department, due date, priority, status, template reference).
- **onboarding_documents** — document verification tracking (document type, name, path, verification status, verified by/at).
- **onboarding_task_templates** — configurable task templates per company/stage (name, department, assigned role, default due days, sort order).

## Stages
`PRE_JOINING → DAY_1 → WEEK_1 → MONTH_1 → PROBATION → COMPLETED`

## REST Endpoints

### Records
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/onboarding?companyId=` | List all for company |
| GET | `/api/v1/onboarding/{id}` | Get by ID |
| POST | `/api/v1/onboarding` | Create new hire |
| PUT | `/api/v1/onboarding/{id}` | Update record |
| PUT | `/api/v1/onboarding/{id}/stage?stage=` | Advance stage |
| PUT | `/api/v1/onboarding/{id}/complete` | Mark completed |
| DELETE | `/api/v1/onboarding/{id}` | Delete record |
| GET | `/api/v1/onboarding/stats?companyId=` | Dashboard stats |

### Tasks
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/onboarding/{recordId}/tasks` | List tasks |
| POST | `/api/v1/onboarding/{recordId}/tasks` | Create task |
| PUT | `/api/v1/onboarding/tasks/{taskId}` | Update task |
| PUT | `/api/v1/onboarding/tasks/{taskId}/complete` | Mark done |
| DELETE | `/api/v1/onboarding/tasks/{taskId}` | Delete task |
| GET | `/api/v1/onboarding/{recordId}/checklist` | Checklist progress |

### Documents
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/onboarding/{recordId}/documents` | List documents |
| POST | `/api/v1/onboarding/{recordId}/documents` | Upload document |
| PUT | `/api/v1/onboarding/documents/{docId}/verify` | Verify/reject |

### Task Templates
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/onboarding/templates?companyId=` | List templates |
| GET | `/api/v1/onboarding/templates/by-stage?companyId=&stage=` | By stage |
| POST | `/api/v1/onboarding/templates` | Create template |
| PUT | `/api/v1/onboarding/templates/{id}` | Update template |
| DELETE | `/api/v1/onboarding/templates/{id}` | Delete template |

## Feature Flags
| Flag | Default | Purpose |
|------|---------|---------|
| `feature.onboarding` | `true` | Enables all onboarding endpoints |
| `feature.onboarding.task_templates` | `true` | Enables configurable task templates |
| `feature.onboarding.checklist` | `true` | Enables employee-facing checklist progress |

## Frontend Pages
- `/onboarding` — Records tab (stats + list + detail with checklist/tasks/documents sub-tabs) + Task Templates tab.
- Hooks: `useOnboarding.ts` — 21 hooks covering records, tasks, documents, checklists, templates.

## Task Template Logic
When a new onboarding record is created, the service checks for active task templates matching the company:
- If templates exist → tasks are created from templates (with template_id reference and computed due dates).
- If no templates → 10 default tasks are created (fallback).

## MVP Boundaries
- No email/Slack notifications on stage change.
- No integration with IT provisioning systems.
- Document upload is a stub (no actual file storage).
- Probation tracking is manual (no auto-reminders).
- Buddy assignment is a string field (not linked to employee records).

## Rollback
Run `V2_7__onboarding_enhancements_rollback.sql`.
Remove `/onboarding` route + nav link.
