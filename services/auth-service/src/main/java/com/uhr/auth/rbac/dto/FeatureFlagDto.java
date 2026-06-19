package com.uhr.auth.rbac.dto;

import java.time.Instant;
import java.util.UUID;

public record FeatureFlagDto(
        UUID id,
        String flagKey,
        boolean enabled,
        String description,
        String scope,
        UUID scopeId,
        Instant updatedAt
) {}
