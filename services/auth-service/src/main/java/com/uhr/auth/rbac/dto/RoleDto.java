package com.uhr.auth.rbac.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoleDto(
        UUID id,
        UUID companyId,
        String code,
        String name,
        String description,
        boolean isSystem,
        boolean isActive,
        List<String> permissions,
        Instant createdAt,
        Instant updatedAt
) {}
