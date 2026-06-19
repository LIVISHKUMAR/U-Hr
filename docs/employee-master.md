# Employee Master & Organization — Phase 1.3

**Phase 1.3 deliverable.** Normalises the Phase 1.0 monolithic
`employees` table into a set of focused 1:1 / 1:N tables and adds the
supporting organisation tables (`locations`, `legal_entities`, `teams`,
`job_titles`). The original `employees` table is **preserved unchanged**
so existing APIs keep working.

## 1. What changed

| New table | Cardinality | Purpose |
|-----------|-------------|---------|
| `employee_personal_details` | 1:1 with `employees` | Sensitive PII (DOB, blood group, marital status, nationality, passport, tax id, SSN, emergency contact) |
| `employee_contact_details`  | 1:1 with `employees` | Personal email, work email, phone, mobile, postal address, preferred channel |
| `employee_job_details`      | 1:1 with `employees` | Current job snapshot (position, department, manager, legal entity, team, location, employment type / status, work mode, joining / probation dates, notice period) |
| `employment_history`        | 1:N with `employees` | Append-only audit of every job change (HIRE / TRANSFER / PROMOTION / DEMOTION / SALARY_CHANGE / SEPARATION / STATUS_CHANGE), effective-dated |
| `reporting_lines`           | 1:N with `employees` | Manager chain with PRIMARY / DOTTED / FUNCTIONAL / PROJECT line types, effective-dated. Partial unique index ensures ≤ 1 open PRIMARY line per employee |
| `locations`                 | 1:N with `companies` | Office / site with address, timezone, is_head_office, is_active |
| `legal_entities`            | 1:N with `companies` | Subsidiary / branch / division for multi-entity payroll |
| `teams`                     | 1:N with `departments` | Squad / group within a department, optional `lead_id` |
| `job_titles`                | 1:N with `companies` | Canonical title catalogue (`Senior Software Engineer`, `HR Business Partner`, …) with `job_family` + `job_level` for HR analytics |

The 4 late-bound FK constraints on `employee_job_details`
(`job_title_id`, `legal_entity_id`, `team_id`, `location_id`) are
added in a `DO $$ ... $$` block after the referenced tables exist.

## 2. Backward compatibility

- The `employees` table is **not modified** — no columns added, no
  indexes dropped, no constraints changed.
- `EmployeeService` still serves reads / writes against `employees`.
- New tables are populated only by new code paths. Existing employees
  will have NULL rows in the new tables until a backfill script (Phase
  1.3 follow-up) runs.
- The migration is idempotent — re-running it is safe.

## 3. JPA entities added (employee-service)

All under `com.uhr.employee.entity`:

- `EmployeePersonalDetails`
- `EmployeeContactDetails`
- `EmployeeJobDetails`
- `EmploymentHistory`
- `ReportingLine`
- `Location`
- `LegalEntity`
- `Team`
- `JobTitle`

Repositories in `com.uhr.employee.repository`:

- `EmployeePersonalDetailsRepository`
- `EmployeeContactDetailsRepository` (with `findAllByPersonalEmailIgnoreCase` and `findAllByMobile` for the duplicate-detection service)
- `EmployeeJobDetailsRepository` (with `countByDepartmentIdAndEmploymentStatus`)
- `EmploymentHistoryRepository`
- `ReportingLineRepository` (with `findActivePrimary` and `findActiveForManager` queries)
- `LocationRepository`
- `LegalEntityRepository`
- `TeamRepository`
- `JobTitleRepository`

## 4. Follow-up (deferred to next round)

These items are intentionally **out of scope** for this chunk and
should be scheduled separately:

1. **EmployeeService rewrite** — populate the new tables alongside the
   legacy `employees` row on `create` / `update`. Suggested approach:
   add an `EmployeeMasterService` that owns the new tables and is
   called from `EmployeeService.create` / `update`.
2. **Duplicate detection service** — a `DuplicateDetectionService` that
   runs on every create / update and flags potential matches on
   `personal_email`, `mobile`, and `employee_id`. Should also add a
   `GET /api/v1/employees/duplicates?email=…&mobile=…` admin endpoint.
3. **Org chart endpoint** — `GET /api/v1/org-chart/root` and
   `GET /api/v1/org-chart/employees/{id}/reports` built on
   `ReportingLineRepository.findActiveForManager` (recursive CTE for
   the full tree).
4. **Custom fields support** — a `entity_custom_fields` table and a
   per-entity JSONB column to allow tenants to add bespoke attributes
   without DDL changes.
5. **Effective dating on departments / positions** — the existing
   `departments` and `positions` tables are point-in-time. A future
   migration should split them into snapshot + history tables.
6. **Frontend** — settings page tabs for Locations, Legal Entities,
   Teams, Job Titles; Employee detail tabs for Personal / Contact /
   Job; Org-chart visualisation.

## 5. Rollback

- `V1_3__employee_master_rollback.sql` drops the 9 new tables in
  FK-safe order. The original `employees` table is unaffected.

## 6. Files added / changed

- `database/migrations/V1_3__employee_master.sql` (new)
- `database/migrations/V1_3__employee_master_rollback.sql` (new)
- `database/schema.sql` (appended new tables for fresh installs)
- 9 JPA entities in `services/employee-service/.../entity/`
- 9 repositories in `services/employee-service/.../repository/`
