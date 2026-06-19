package com.uhr.auth.rbac.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record UpsertFieldPermissionRequest(
        @NotNull UUID roleId,
        @NotBlank String entityType,
        @NotBlank String fieldName,
        @NotBlank @Pattern(regexp = "HIDDEN|READ|WRITE|MASK",
                message = "accessLevel must be HIDDEN|READ|WRITE|MASK") String accessLevel,
        String maskPattern
) {}
