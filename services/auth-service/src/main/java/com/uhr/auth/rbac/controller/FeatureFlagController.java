package com.uhr.auth.rbac.controller;

import com.uhr.auth.helper.AuthHelper;
import com.uhr.auth.rbac.dto.FeatureFlagDto;
import com.uhr.auth.rbac.dto.ToggleFeatureFlagRequest;
import com.uhr.auth.rbac.entity.FeatureFlag;
import com.uhr.auth.rbac.service.FeatureFlagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/feature-flags")
@RequiredArgsConstructor
public class FeatureFlagController {

    private final FeatureFlagService service;
    private final AuthHelper authHelper;

    @GetMapping
    public List<FeatureFlagDto> list() {
        return service.listAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/{key}")
    public ResponseEntity<FeatureFlagDto> get(@PathVariable String key) {
        return service.findByKey(key)
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{key}/enabled")
    public boolean isEnabled(@PathVariable String key) {
        return service.isEnabled(key);
    }

    @PutMapping("/{key}")
    @PreAuthorize("hasAuthority('PERM_feature_flag.manage')")
    @com.uhr.auth.audit.Auditable(action = "FEATURE_FLAG_TOGGLE", module = "settings", entityType = "FeatureFlag")
    public FeatureFlagDto toggle(@PathVariable String key, @Valid @RequestBody ToggleFeatureFlagRequest req) {
        return toDto(service.upsert(key, req.enabled(), null, currentUserId()));
    }

    private UUID currentUserId() {
        return authHelper.currentUserId();
    }

    private FeatureFlagDto toDto(FeatureFlag f) {
        return new FeatureFlagDto(f.getId(), f.getFlagKey(),
                Boolean.TRUE.equals(f.getEnabled()),
                f.getDescription(), f.getScope(), f.getScopeId(), f.getUpdatedAt());
    }
}
