package com.uhr.auth.rbac.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record AssignRoleRequest(
        @NotNull UUID userId,
        @NotNull UUID roleId,
        UUID companyId,
        LocalDate effectiveFrom,
        LocalDate effectiveTo
) {}
