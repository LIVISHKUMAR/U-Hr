package com.uhr.auth.rbac.dto;

import java.time.LocalDate;
import java.util.UUID;

public record UserRoleDto(
        UUID id,
        UUID userId,
        UUID roleId,
        UUID companyId,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        UUID assignedBy,
        boolean isActive
) {}
