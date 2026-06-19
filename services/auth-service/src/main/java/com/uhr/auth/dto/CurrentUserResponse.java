package com.uhr.auth.dto;

import com.uhr.auth.entity.User;
import com.uhr.auth.rbac.dto.UserRbacContext;

import java.util.List;
import java.util.UUID;

/**
 * Payload returned by {@code GET /api/v1/auth/me}. The legacy {@code role}
 * field is always present; {@code roles} and {@code permissions} are
 * populated from the RBAC v2 context when available so the frontend can
 * drive permission-aware UI.
 */
public record CurrentUserResponse(
        UUID id,
        String username,
        String email,
        String fullName,
        String role,
        List<String> roles,
        List<String> permissions,
        UUID companyId,
        boolean isActive
) {
    public static CurrentUserResponse from(User u) {
        return from(u, null);
    }

    public static CurrentUserResponse from(User u, UserRbacContext ctx) {
        List<String> roles = ctx != null && ctx.roles() != null && !ctx.roles().isEmpty()
                ? ctx.roles()
                : (u.getRole() != null ? List.of(u.getRole()) : List.of());
        List<String> perms = ctx != null && ctx.permissions() != null ? ctx.permissions() : List.of();
        return new CurrentUserResponse(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getRole(),
                roles,
                perms,
                u.getCompanyId(),
                Boolean.TRUE.equals(u.getIsActive())
        );
    }
}
