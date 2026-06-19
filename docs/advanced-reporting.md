# Advanced Reporting (Phase 3.10)

Custom report templates, scheduled generation, CSV/PDF export, and report builder.

## Feature Flags

| Flag | Default | Description |
|------|---------|-------------|
| `feature.reports.advanced` | true | Advanced reporting with custom templates. |
| `feature.reports.scheduled` | true | Scheduled report generation. |
| `feature.reports.export.csv` | true | CSV export for reports. |
| `feature.reports.export.pdf` | true | PDF export for reports. |

## Database Schema

New tables in `V2_13__advanced_reporting.sql`:

- **report_templates** – Saved report configurations (data source, filters as JSON, columns, sort).
- **scheduled_reports** – Cron-based scheduling per template (cron expression, recipients, format, next run).
- **report_runs** – Execution history (status, row count, file path, error, timing).

## REST API

Base path: `/api/v1/reports`

### Report Templates

| Method | Path | Description |
|--------|------|-------------|
| GET | `/templates?companyId=` | List templates |
| GET | `/templates/{id}` | Get one template |
| POST | `/templates` | Create template |
| PUT | `/templates/{id}` | Update template |
| DELETE | `/templates/{id}` | Delete template |
| POST | `/templates/{id}/run?companyId=&format=CSV` | Run report |
| GET | `/templates/{id}/runs` | Run history for template |

### Export

| Method | Path | Description |
|--------|------|-------------|
| GET | `/export/csv?companyId=&dataSource=` | Download CSV |
| GET | `/export/pdf?companyId=&dataSource=` | Download PDF |

### Scheduled Reports

| Method | Path | Description |
|--------|------|-------------|
| GET | `/scheduled?companyId=` | List schedules |
| GET | `/scheduled/{id}` | Get one schedule |
| POST | `/scheduled` | Create schedule |
| PUT | `/scheduled/{id}` | Update schedule |
| DELETE | `/scheduled/{id}` | Delete schedule |

### Run History

| Method | Path | Description |
|--------|------|-------------|
| GET | `/runs?companyId=` | All runs |

## Data Sources

| Source | Columns Available |
|--------|------------------|
| `employee` | Department, Total, Active, On Leave, Exited |
| `leave` | Leave Type, Applied, Approved, Rejected, Cancelled |
| `attendance` | Metric, Value |
| `payroll` | Month, Year, Gross, Deductions, Net |
| `performance` | Cycle, Participants, Avg Rating, Completed |
| `training` | Program, Enrolled, Completed, Completion Rate |

## Frontend

### Pages

- `/advanced-reports` – AdvancedReportingPage with 4 tabs:
  - **Templates** – CRUD table, create modal, run button.
  - **Scheduled** – Cron-based scheduling, create modal with cron input.
  - **Run History** – Status, format, rows, file size, timing.
  - **Builder** – Data source picker, JSON filters, column selector, CSV/PDF export buttons.

### Hooks (`useAdvancedReporting.ts`)

- `useReportTemplates(companyId)` – CRUD + run.
- `useReportRuns(companyId)` – List runs.
- `useScheduledReports(companyId)` – CRUD schedules.
- `useReportExport()` – CSV + PDF download via blob.

## Key Decisions

- **CSV export is a stub** — returns hardcoded data per data source. Real implementation would query each service via RestTemplate.
- **PDF export is a text stub** — returns `%PDF-1.4` header + pipe-delimited text. Real implementation requires a PDF library (iText, Flying Saucer).
- **Scheduling is configuration-only** — `next_run_at` is computed but no scheduler job runs. Real scheduling requires `@Scheduled` or Quartz.
- **Filters are JSON strings** — stored as JSONB, not parsed by the service. Real implementation would build SQL/REST queries from filter objects.
- **Report runs track execution** — status, row count, file path, timing, error message for audit trail.
- Entities live in `analytics-service`.
