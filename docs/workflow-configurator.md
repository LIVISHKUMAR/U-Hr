# Workflow Engine Configurator (Phase 2.4)

## Scope
HR / Admin can manage **approval workflow definitions** and their
**step templates** without redeploying code.

## New tables
- `workflow_step_templates(workflow_key, step_number, approver_role, approver_employee_id, description, is_required, sla_hours)` — one row per step in a workflow template.

## Backend
- Entity: `WorkflowStepTemplate`.
- Repo: `WorkflowStepTemplateRepository`.
- Service: `WorkflowTemplateService` (workflow CRUD + step-template replace).
- Controller: `WorkflowTemplateController` at `/api/v1/approvals/workflows/**`.

## Endpoints
| Method | Path | Role |
|--------|------|------|
| GET    | `/api/v1/approvals/workflows` | any authed |
| GET    | `/api/v1/approvals/workflows/active` | any authed |
| GET    | `/api/v1/approvals/workflows/{id}` | any authed |
| POST   | `/api/v1/approvals/workflows` | HR_MANAGER+ |
| PUT    | `/api/v1/approvals/workflows/{id}` | HR_MANAGER+ |
| DELETE | `/api/v1/approvals/workflows/{id}` | HR_MANAGER+ |
| GET    | `/api/v1/approvals/workflows/{workflowKey}/steps` | any authed |
| PUT    | `/api/v1/approvals/workflows/{workflowKey}/steps` | HR_MANAGER+ (replaces all steps) |

## Frontend
- `packages/web/src/pages/admin/WorkflowsConfigPage.tsx`
  - List of workflows with **Steps / Edit / Delete** actions
  - "Seed Defaults" button to call `POST /api/v1/approvals/seed` and create
    the four baseline workflows (LEAVE / ATTENDANCE_REG / EXPENSE / SEPARATION)
  - Step-template editor: add/remove rows, set approver role, SLA, required
- Hooks: `packages/web/src/hooks/useWorkflows.ts`
- API: `workflowsApi` in `services/api.ts`
- Route: `/admin/workflows`

## Migration
`database/migrations/V2_3__workflow_step_templates.sql` (+ rollback).
Feature flag: `feature.approval.workflow_templates` (default true).

## Rollback
- Run `V2_3__workflow_step_templates_rollback.sql`.
- Remove the `/admin/workflows` route + nav link.
- Existing workflows + their request-time steps continue to work — only the
  template-editor UI is removed.

## MVP boundary
- Step templates are *advisory*; the request-time `ApprovalStep` rows are
  still created by `ApprovalService.submit()` using the existing hard-coded
  logic. Wiring the template into the step-creation path is a follow-up.
- No "publish a new version" / version-history of templates yet.
- No visual flow-chart editor (text rows only).
