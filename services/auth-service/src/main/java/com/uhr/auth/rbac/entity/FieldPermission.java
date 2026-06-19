package com.uhr.auth.rbac.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Per-role per-field access masking. {@code accessLevel} values:
 * <ul>
 *   <li>{@code HIDDEN} – the field is omitted from API responses.</li>
 *   <li>{@code READ} – the raw value is returned.</li>
 *   <li>{@code WRITE} – read + accept on writes.</li>
 *   <li>{@code MASK} – partially obscured value per {@code maskPattern}.</li>
 * </ul>
 *
 * Enforcement lives in service-layer {@code FieldMaskingService} beans in
 * each module-service (employee-service, payroll-service, etc.) and is
 * gated by the {@code feature.field_permissions} flag.
 */
@Entity
@Table(name = "field_permissions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_field_perm", columnNames = {"role_id", "entity_type", "field_name"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FieldPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "role_id", nullable = false)
    private UUID roleId;

    @Column(name = "entity_type", nullable = false, length = 80)
    private String entityType;

    @Column(name = "field_name", nullable = false, length = 120)
    private String fieldName;

    @Column(name = "access_level", nullable = false, length = 20)
    private String accessLevel;

    @Column(name = "mask_pattern", length = 60)
    private String maskPattern;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
