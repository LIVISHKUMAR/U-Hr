package com.uhr.auth.rbac.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpsertPermissionRequest(
        @NotBlank @Pattern(regexp = "^[a-z0-9_]+\\.[a-z0-9_.]+$",
                message = "code must be lowercase resource.action e.g. employee.read") String code,
        @NotBlank String resource,
        @NotBlank String action,
        String description
) {}
