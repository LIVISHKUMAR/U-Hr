package com.uhr.auth.rbac.dto;

import java.util.List;
import java.util.UUID;

/**
 * Aggregated view returned to module-services (and embedded in JWT claims)
 * representing the full RBAC context for a single user.
 */
public record UserRbacContext(
        UUID userId,
        String legacyRole,
        List<String> roles,
        List<String> permissions
) {
    public boolean hasPermission(String code) {
        return permissions != null && permissions.contains(code);
    }

    public boolean hasRole(String code) {
        return (roles != null && roles.contains(code))
                || (legacyRole != null && legacyRole.equals(code));
    }
}
