package com.uhr.auth.rbac.dto;

import jakarta.validation.constraints.NotNull;

public record ToggleFeatureFlagRequest(
        @NotNull Boolean enabled
) {}
