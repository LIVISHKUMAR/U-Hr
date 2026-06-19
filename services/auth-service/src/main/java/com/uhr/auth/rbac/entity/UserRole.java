package com.uhr.auth.rbac.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Assignment of a {@link Role} to a {@code users} row. A user can hold
 * multiple active roles simultaneously (multi-role); legacy single-role
 * behaviour from {@code users.role} continues to work when the
 * {@code feature.rbac.v2} flag is disabled.
 *
 * Effective dating is supported via {@code effective_from} / {@code effective_to}.
 */
@Entity
@Table(name = "user_roles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_role", columnNames = {"user_id", "role_id", "company_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRole {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "role_id", nullable = false)
    private UUID roleId;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "assigned_by")
    private UUID assignedBy;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @PrePersist
    public void prePersist() {
        if (effectiveFrom == null) effectiveFrom = LocalDate.now();
        if (assignedAt == null) assignedAt = Instant.now();
        if (isActive == null) isActive = true;
    }
}
