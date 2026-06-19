package com.uhr.auth.rbac.dto;

import java.util.UUID;

public record PermissionDto(
        UUID id,
        String code,
        String resource,
        String action,
        String description,
        boolean isSystem
) {}
