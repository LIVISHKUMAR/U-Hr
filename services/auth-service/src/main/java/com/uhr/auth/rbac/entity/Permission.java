package com.uhr.auth.rbac.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * A canonical permission. Codes follow {@code resource.action} (e.g.
 * {@code employee.read}, {@code payroll.run}). Permissions are seeded by
 * the {@code RbacSeeder} and should not be created at runtime except by
 * SUPER_ADMIN.
 */
@Entity
@Table(name = "permissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "code", nullable = false, length = 120, unique = true)
    private String code;

    @Column(name = "resource", nullable = false, length = 80)
    private String resource;

    @Column(name = "action", nullable = false, length = 80)
    private String action;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (isSystem == null) isSystem = true;
    }
}
