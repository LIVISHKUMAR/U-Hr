# RBAC v2 — Rollout & Operations Guide

**Phase 1.1 deliverable.** Additive, backward-compatible replacement of the
single-string `users.role` model with a multi-role + permission model, field
masking, feature flags, login audit, and password-reset flow.

## 1. What changed

| Area | Before | After |
|------|--------|-------|
| Roles | Single `users.role` VARCHAR | Multi-role via `user_roles` table (legacy column still authoritative when flag is off) |
| Permissions | Hard-coded `hasRole('SUPER_ADMIN')` checks in `@PreAuthorize` | Database-backed permission catalogue (`permissions` + `role_permissions`) with `PERM_resource.action` authority names |
| Field masking | None | `field_permissions` table with HIDDEN/READ/WRITE/MASK + `FieldMaskingService` in each module service |
| Feature flags | None | `feature_flags` table with 30s in-process cache; admin API at `/api/v1/feature-flags` |
| Login audit | None | `login_attempts` table populated on every login (success/failure) when `feature.login_audit` is on (default on) |
| Password reset | None | `password_reset_tokens` table; 60-min TTL, SHA-256 hashed, single-use |

## 2. Feature flags

All flags are seeded by `RbacSeeder` (idempotent).

| Key | Default | Purpose |
|-----|---------|---------|
| `feature.rbac.v2`             | OFF | Switches JwtService to the new multi-role + permissions claim shape |
| `feature.field_permissions`   | OFF | Enables `FieldMaskingService` in module services (e.g. employee-service) |
| `feature.login_audit`         | ON  | Records every login attempt to `login_attempts` |
| `feature.audit.extended`      | OFF | Reserved for Phase 1.2 (extended audit pipeline) |

### Toggling

```
# As SUPER_ADMIN
curl -X PUT -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"enabled":true}' \
     http://localhost:8080/api/v1/feature-flags/feature.rbac.v2
```

Read endpoints (`GET /api/v1/feature-flags`, `/feature-flags/{key}`,
`/feature-flags/{key}/enabled`) are public so the frontend can hide
gated UI without a token.

## 3. JWT claim shape

Legacy token (issued when `feature.rbac.v2` is OFF):
```json
{ "sub":"<uuid>", "role":"MANAGER", "companyId":"...", "type":"access", ... }
```

v2 token (issued when `feature.rbac.v2` is ON):
```json
{
  "sub": "<uuid>",
  "role": "MANAGER",
  "roles": ["MANAGER","HR_MANAGER"],
  "perms": ["employee.read","leave.approve", ...],
  "companyId": "...",
  "type": "access"
}
```

Spring Security authorities produced by the JwtAuthFilter (both
auth-service and employee-service):

- `ROLE_<code>` for every role in `roles` (and the legacy `role` claim)
- `PERM_resource.action` for every permission in `perms`

Existing `@PreAuthorize("hasRole('SUPER_ADMIN')")` continues to work;
new code should prefer `@PreAuthorize("hasAuthority('PERM_employee.read')")`.

## 4. Rollout playbook

1. **Deploy V1.1 migration** (`database/migrations/V1_1__rbac_foundation.sql`).
   The script is additive and idempotent — safe to re-run.
2. **Deploy new auth-service** (v2 OFF by default). Verify existing
   users can still log in. `/api/v1/auth/login` returns the legacy
   token shape.
3. **Per tenant / per environment**, flip `feature.rbac.v2` ON for a
   small pilot group (e.g. one HR_ADMIN). New tokens will carry
   `roles` + `perms`; existing sessions expire after the access token
   TTL (1h).
4. **Verify** by decoding a fresh token: `jwt.io` or
   `jq -R 'split(".") | .[1] | @base64d | fromjson' <<< "$TOKEN"`.
5. **Once GREEN across tenants**, leave the flag ON permanently. The
   `role` claim is always present so legacy services keep working.
6. **Rollback:** set `feature.rbac.v2` back to OFF (instant, no
   re-deploy). New tokens revert to the legacy shape immediately.

## 5. Backward compatibility guarantees

- `users.role` column is unchanged. Existing reads keep working.
- Legacy JWT path produces a token that grants the same
  `ROLE_<role>` authority it always did.
- `UserRbacContext.legacyRole` is always populated, regardless of
  flag state.
- `RbacService.contextFor(user)` returns a non-empty `roles` list
  derived from `legacyRole` even when v2 is OFF, so downstream
  consumers (employee-service) do not have to branch on the flag.

## 6. Files added / changed

### Database
- `database/migrations/V1_1__rbac_foundation.sql` (new, 9 tables + seeds)
- `database/migrations/V1_1__rbac_foundation_rollback.sql` (new)
- `database/schema.sql` (updated to inline new tables + flag seeds for fresh installs)

### auth-service
- `config/RbacSeeder.java` (new)
- `config/SecurityConfig.java` (`@EnableMethodSecurity` + new permitAll rules)
- `controller/AuthController.java` (added /me, /password-reset/{request,confirm}, /login, /refresh)
- `controller/HealthController.java` (unchanged)
- `rbac/controller/RoleController.java` (new)
- `rbac/controller/PermissionController.java` (new)
- `rbac/controller/UserRoleController.java` (new)
- `rbac/controller/FieldPermissionController.java` (new)
- `rbac/controller/FeatureFlagController.java` (new)
- `rbac/entity/*.java` (9 new entities)
- `rbac/repository/*.java` (9 new repositories)
- `rbac/dto/*.java` (13 new DTOs)
- `rbac/service/FeatureFlagService.java` (new, 30s cache)
- `rbac/service/RbacService.java` (new, contextFor + CRUD)
- `rbac/service/LoginAuditService.java` (new, REQUIRES_NEW)
- `rbac/service/PasswordResetService.java` (new, SHA-256 + 60min TTL)
- `rbac/service/FieldPermissionService.java` (new)
- `security/JwtService.java` (overloaded to accept `UserRbacContext`)
- `security/JwtAuthFilter.java` (multi-claim authority builder)
- `service/AuthService.java` (login + refresh, audit calls, lockout)
- `dto/CurrentUserResponse.java` (added roles[] + permissions[])
- `exception/GlobalExceptionHandler.java` (IllegalArgumentException, IllegalStateException)

### employee-service
- `security/JwtAuthFilter.java` (multi-claim authority builder)
- `security/AuthContext.java` (new, AuthContext helper)
- `service/FieldMaskingService.java` (new, default sensitive field set)
- `service/EmployeeService.java` (calls `maskForCurrentUser` on read paths)

### api-gateway
- `src/main/resources/application.yml` (added `/api/v1/feature-flags/**` and `/api/v1/admin/rbac/**` routes)

### Frontend
- `src/store/authStore.ts` (added roles[], permissions[]; `userHasPermission` helper)
- `src/services/authApi.ts` (added admin endpoints, password reset, field/role/permission/flag/role-assignment DTOs)
- `src/hooks/usePermission.ts` (new)
- `src/components/PermissionGate.tsx` (new)
- `src/pages/admin/RbacRolesPage.tsx` (new)
- `src/pages/admin/RbacPermissionsPage.tsx` (new)
- `src/pages/admin/RbacUserRolesPage.tsx` (new)
- `src/pages/admin/RbacFieldPermissionsPage.tsx` (new)
- `src/pages/admin/FeatureFlagsPage.tsx` (new)
- `src/App.tsx` (added admin routes)

## 7. Operational notes

- **Cache invalidation:** `FeatureFlagService` keeps a 30s in-process
  cache. Toggling a flag via the admin API invalidates immediately.
- **Permissions seeded:** 47 canonical permissions across
  employee/attendance/leave/payroll/recruitment/performance/training/benefits/
  compliance/separation/onboarding/analytics/approval/rbac/settings/feature_flag/audit.
  Add new permissions only via the `RbacSeeder` catalogue or the
  admin API.
- **System roles:** 9 seeded (SUPER_ADMIN, HR_ADMIN, HR_MANAGER,
  HR_EXECUTIVE, PAYROLL_MANAGER, MANAGER, TEAM_LEAD, EMPLOYEE,
  AUDITOR). System roles cannot be renamed or deleted via the API.
- **Effective dating:** `user_roles.effective_from` /
  `effective_to` are honoured by `RbacService.contextFor`.
- **Local user data:** the bootstrap admin (`admin@uhr` /
  `admin123`) is automatically granted `SUPER_ADMIN` on startup.

## 8. Test plan

- Unit: `RbacV2IntegrationTest` (auth-service) — verifies legacy and
  v2 JWT claim shapes.
- Manual: log in as each seeded role, decode the token at jwt.io,
  confirm the expected roles/permissions are present.
- Frontend: open the admin pages (Settings → tabs) as SUPER_ADMIN;
  confirm all CRUD works. As HR_MANAGER, confirm permission/role
  management is read-only and 403s on write.
