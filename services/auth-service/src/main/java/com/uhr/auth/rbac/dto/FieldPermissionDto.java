package com.uhr.auth.rbac.dto;

import java.util.UUID;

public record FieldPermissionDto(
        UUID id,
        UUID roleId,
        String entityType,
        String fieldName,
        String accessLevel,
        String maskPattern
) {}
