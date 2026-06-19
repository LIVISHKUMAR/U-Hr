# Audit Logging — Phase 1.2

**Phase 1.2 deliverable.** Structured, queryable, permission-aware audit
logging built on top of the Phase 1.0 `audit_logs` table.

## 1. What is captured

Every row in `audit_logs` includes the legacy Phase 1.0 columns
(`id`, `user_id`, `action`, `entity_type`, `entity_id`, `old_values`,
`new_values`, `ip_address`, `created_at`) plus the Phase 1.2 additions:

| Column | Source | Notes |
|--------|--------|-------|
| `actor_username` | `Authentication.getName()` | Always set when authenticated |
| `actor_role`     | first `ROLE_*` authority       | Used for quick role-based queries |
| `company_id`     | User.companyId (via principal) | Optional |
| `module`         | `@Auditable(module=...)` or controller class | e.g. `rbac`, `auth`, `employee` |
| `outcome`        | computed | `SUCCESS`, `FAILURE`, or `DENIED` |
| `http_method`    | request | `GET`, `POST`, `PUT`, `DELETE`, `PATCH` |
| `path`           | request URI | truncated to 500 chars |
| `request_id`     | `X-Request-Id` header | gateway / client supplied |
| `correlation_id` | `X-Correlation-Id` header | gateway / client supplied |
| `duration_ms`    | measured in `AuditAspect` | only for `@Auditable` methods |
| `error_message`  | thrown exception | only for FAILURE / DENIED |
| `user_agent`     | request header | truncated to 500 chars |
| `changed_fields` | jsonb | reserved for diff rows (not yet populated) |
| `metadata`       | jsonb | `captureArgs=true` and `captureResult=true` payloads |

## 2. How events are produced

### a) `@Auditable` annotation

Mark a method or class. The `AuditAspect` (AOP) intercepts the call
and writes a row via `AuditService.record(...)`. Writes use
`Propagation.REQUIRES_NEW` so a failure here never rolls back the
business transaction.

```java
@Auditable(action = "EMPLOYEE_UPDATE",
           module  = "employee",
           entityType = "Employee",
           captureArgs = true)
public Employee update(UUID id, Employee e) { ... }
```

Outcomes:

- successful return → `SUCCESS`
- thrown `AccessDeniedException` → `DENIED` (and re-thrown)
- any other thrown `Throwable` → `FAILURE` (and re-thrown)

### b) Explicit `AuditService` calls

For events that are not single method invocations (e.g. login flow
which spans `AuthService.login`):

```java
auditService.recordSuccess("LOGIN_SUCCESS", "auth", "User", userId, null, ...);
auditService.recordFailure("LOGIN_FAILURE", "auth", "User", userId, "invalid password");
auditService.recordDenied ("EXPORT_DENIED",  "reports", "Payroll", null, "no PERM_payroll.export");
```

These honour the same `feature.audit.extended` gate.

## 3. Gating

`feature.audit.extended` (default OFF) — when off, the AOP aspect
still runs (cheap) but `AuditService.record` becomes a no-op.

`feature.login_audit` — independent flag for the dedicated
`login_attempts` table populated by `LoginAuditService`. Both flags
may be on simultaneously; they write to two separate tables by design.

## 4. Endpoints

```
GET /api/v1/audit-logs
GET /api/v1/audit-logs/recent?actorUsername=...
```

Both require `PERM_audit.read` and a valid access token.

Query parameters on `GET /api/v1/audit-logs`:

| Param | Type | Description |
|-------|------|-------------|
| `page`        | int (default 0)         | Page number (max 200 rows / page) |
| `size`        | int (default 50)        | Page size (capped at 200) |
| `actorUsername` | string                | Exact match |
| `module`      | string                  | Exact match |
| `action`      | string                  | Exact match |
| `outcome`     | `SUCCESS`/`FAILURE`/`DENIED` | Exact match |
| `entityType`  | string                  | Exact match |
| `entityId`    | UUID                    | Exact match |
| `since`       | ISO-8601 instant        | `createdAt >= since` |
| `until`       | ISO-8601 instant        | `createdAt < until` |

Response is a Spring `Page<AuditLogDto>` sorted by `createdAt DESC`.

## 5. Coverage in Phase 1.2

The annotation is wired into the following admin endpoints:

- `RoleController` — `create`, `update`, `delete`
- `PermissionController` — `create`, `update`, `delete`
- `UserRoleController` — `assign`, `revoke`
- `FeatureFlagController` — `toggle`

AuthService explicitly records:

- `LOGIN_SUCCESS` — successful login (after `lastLoginAt` update)
- `LOGIN_FAILURE` — bad credentials, blank credentials, locked
  account, inactive account, lockout
- `LOGIN_REFRESH_FAILURE` — invalid refresh token (via `LOGIN_FAILURE`)

Employee-service and other module services can adopt the same
annotation by adding a dependency on the `auth-service` audit JAR
or by replicating `AuditAspect` + `AuditService` into a shared
module. Phase 1.3 will lift these into a shared library.

## 6. Operational notes

- `audit_logs` grows quickly. A retention job (Phase 1.2 follow-up)
  will move rows older than 365 days to `audit_logs_archive` (a
  partitioned table with monthly partitions).
- Indexes added in V1_2: `actor_username`, `module`, `outcome`,
  `company_id`, `request_id`, `created_at DESC`.
- The Phase 1.0 `com.uhr.auth.config.AuditAspect` is left in place
  for log-only tracing; it writes to slf4j and does not duplicate
  the structured rows.

## 7. Files added / changed

- `database/migrations/V1_2__audit_extended.sql` (new)
- `database/migrations/V1_2__audit_extended_rollback.sql` (new)
- `services/auth-service/.../audit/AuditLog.java` (new entity)
- `services/auth-service/.../audit/AuditLogRepository.java` (new)
- `services/auth-service/.../audit/AuditService.java` (new)
- `services/auth-service/.../audit/AuditAspect.java` (new)
- `services/auth-service/.../audit/Auditable.java` (new annotation)
- `services/auth-service/.../audit/AuditLogDto.java` (new DTO)
- `services/auth-service/.../controller/AuditLogController.java` (new)
- `services/auth-service/.../rbac/controller/RoleController.java` (annotated)
- `services/auth-service/.../rbac/controller/PermissionController.java` (annotated)
- `services/auth-service/.../rbac/controller/UserRoleController.java` (annotated)
- `services/auth-service/.../rbac/controller/FeatureFlagController.java` (annotated)
- `services/auth-service/.../service/AuthService.java` (explicit audit calls)
- `services/api-gateway/.../application.yml` (added `/api/v1/audit-logs/**` route)
