# Manager Dashboard (Phase 2.5)

## Scope
A dedicated `/manager` page that gives line managers an at-a-glance view
of their team: headcount, pending approvals, on-leave, late-comers,
overtime alerts, expiring documents, and quick links.

## Backend
- `employee-service` adds:
  - `ManagerDashboardService` — returns a summary map with team roster
    (active headcount) and placeholder counts for cross-service KPIs.
  - `ManagerDashboardController` at `/api/v1/manager/**` with:
    - `GET /api/v1/manager/team-summary?managerId=…`
    - `GET /api/v1/manager/team/{managerId}/direct-reports`
- Gateway route: `/api/v1/manager/**` → `employee-service`.

## Cross-service enrichment (MVP placeholder)
The summary returns zeros for `pendingApprovals`, `onLeaveToday`,
`lateToday`, `expiringDocuments30d`, and `otAlerts`. The dashboard
overlays real values by calling:

- `GET /api/v1/approvals?status=OPEN`             → pending approvals (open requests)
- `GET /api/v1/manager/delegations/mine`         → active delegations
- `GET /api/v1/documents/expiring?days=30`        → expiring docs

The remaining KPIs (on-leave / late / OT) require cross-service
`RestTemplate` calls into leave-service + attendance-service, which is
a follow-up enhancement. The dashboard's cards show `0` (or 30d expiring
docs count) and the layout is stable.

## Frontend
- `packages/web/src/pages/manager/ManagerDashboardPage.tsx`:
  - 8 KPI cards (Team Size, Active, Pending Approvals, Active
    Delegations, On Leave, Late, OT Alerts, Expiring Docs 30d) with
    click-through to relevant admin pages.
  - **Team Roster** table (name, status, joined-on).
  - **Quick Actions** sidebar.
  - **Top 5 Pending Approvals** table when there are open approvals.
- Hooks: `hooks/useManager.ts` (`useTeamSummary`, `useDirectReports`).
- Route: `/manager` (Self Service nav group → "Manager Hub").

## Auth context
The dashboard reads `user.employeeId` from `useAuthStore` to derive
the manager. In a richer integration, the JWT's `sub` (or a new
`employeeId` claim) is used.

## Rollback
- Delete `ManagerDashboardService` + `ManagerDashboardController`.
- Remove `/api/v1/manager/**` gateway route.
- Remove `/manager` route + nav link.

## MVP boundary
- Cross-service KPIs (on-leave / late / OT) are placeholders.
- No team leave calendar widget yet (a heatmap or month-grid requires
  more endpoint work).
- No birthday/anniversary widget (not part of the current scope).
