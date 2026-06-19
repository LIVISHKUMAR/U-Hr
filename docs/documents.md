# Document Module (Phase 2.3)

## Scope
Centralised document repository with versioning, per-document access control, expiry tracking, and an immutable audit trail.

## Data model
| Table | Purpose |
|-------|---------|
| `documents` | Master record (name, category, owner, current version, expiry, status) |
| `document_versions` | Immutable version history (number, storage path, change note, uploaded_by) |
| `document_access` | Per-employee OR per-role access grant (READ / WRITE / DELETE), optionally time-bound |
| `document_audit_logs` | Immutable audit log: CREATED, UPDATED, NEW_VERSION, ACCESS_GRANTED, ACCESS_REVOKED, ARCHIVED, DELETED |
| `retention_policies` | Per-category retention rule (years + archive-after) — used by Phase 2.7 compliance |

## Backend
Owned by `employee-service` (no new microservice; keeps MVP footprint small).

- Entities: `Document`, `DocumentVersion`, `DocumentAccess`, `DocumentAuditLog`.
- Repos: `DocumentRepository`, `DocumentVersionRepository`, `DocumentAccessRepository`, `DocumentAuditLogRepository`.
- Service: `DocumentService` (CRUD, version upload, access grant/revoke, audit, expiry scan).
- Controller: `DocumentController` at `/api/v1/documents/**`.
- Routes via `api-gateway`: `/api/v1/documents/**` → `employee-service`.

## Endpoints
| Method | Path | Role |
|--------|------|------|
| GET    | `/api/v1/documents?companyId&status` | any authed |
| GET    | `/api/v1/documents/owner/{id}` | any authed |
| GET    | `/api/v1/documents/{id}` | any authed |
| POST   | `/api/v1/documents` | HR_MANAGER, HR_EXECUTIVE, SUPER_ADMIN |
| PUT    | `/api/v1/documents/{id}` | HR |
| POST   | `/api/v1/documents/{id}/archive` | HR_MANAGER+ |
| DELETE | `/api/v1/documents/{id}` (soft) | HR_MANAGER+ |
| GET    | `/api/v1/documents/{id}/versions` | any authed |
| POST   | `/api/v1/documents/{id}/versions` | HR |
| GET    | `/api/v1/documents/{id}/access` | any authed |
| GET    | `/api/v1/documents/access/user/{employeeId}` | any authed |
| POST   | `/api/v1/documents/{id}/access` | HR_MANAGER+ |
| DELETE | `/api/v1/documents/{id}/access/{employeeId}` | HR_MANAGER+ |
| GET    | `/api/v1/documents/{id}/audit` | HR_MANAGER+ |
| GET    | `/api/v1/documents/expiring?days=30` | any authed |
| GET    | `/api/v1/documents/{id}/download` | any authed (returns metadata; actual file streaming in later phase) |

## Frontend
- `packages/web/src/pages/admin/DocumentsPage.tsx`
  - Tab **All**: list of documents with quick filters
  - Tab **Expiring**: list of documents expiring in next 30 days
  - Detail modal: 3 sub-tabs **Versions / Access / Audit** + Upload / Grant / Archive / Delete actions
- Hooks: `packages/web/src/hooks/useDocuments.ts` (15 hooks).
- API: `documentsApi` added to `services/api.ts`.
- Route: `/admin/documents` (Admin nav group).

## Storage
**MVP stub**: `storage_path` is just a string. The MVP controller returns
metadata for `/download`; actual file streaming can be added later by
plugging in S3 / MinIO / local disk. The field is already
`storage_provider` + `storage_path` to make that swap trivial.

## Feature flags
- `feature.documents.v2` (default true)
- `feature.documents.access` (default true)
- `feature.documents.expiry_alerts` (default true) — expiry alert cron is a stub for now.

## Rollback
1. Run `V2_2__documents_rollback.sql`.
2. Remove `/admin/documents` route + nav link.

## MVP boundary
- No actual file storage backend wired.
- No scheduled expiry-alert cron (call `GET /api/v1/documents/expiring` manually or via cron in a later phase).
- No chunked upload / antivirus scan.
- No full-text search across documents (Postgres `tsvector` is a Phase 2.7+ addition).
