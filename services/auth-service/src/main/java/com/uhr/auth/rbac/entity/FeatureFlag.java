package com.uhr.auth.rbac.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Runtime-toggleable feature flag. The {@code feature.rbac.v2} flag in
 * particular gates whether the new multi-role / permission JWT shape is
 * issued. See {@code docs/rbac_v2.md} for the rollout plan.
 */
@Entity
@Table(name = "feature_flags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "flag_key", nullable = false, unique = true, length = 120)
    private String flagKey;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = false;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "scope", nullable = false, length = 40)
    private String scope = "GLOBAL";

    @Column(name = "scope_id")
    private UUID scopeId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "updated_by")
    private UUID updatedBy;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (enabled == null) enabled = false;
        if (scope == null) scope = "GLOBAL";
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
