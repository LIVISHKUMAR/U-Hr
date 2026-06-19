package com.uhr.auth.rbac.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record UpsertRoleRequest(
        UUID companyId,
        @NotBlank @Size(max = 80) String code,
        @NotBlank @Size(max = 150) String name,
        String description,
        Boolean isActive,
        List<String> permissionCodes
) {}
