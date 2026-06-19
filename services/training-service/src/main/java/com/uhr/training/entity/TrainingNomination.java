package com.uhr.training.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "training_nominations")
public class TrainingNomination {
    public enum NominationStatus {
        NOMINATED, MANAGER_APPROVED, LND_APPROVED, APPROVED, REJECTED, ENROLLED, COMPLETED, DROPPED, CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID companyId;

    @Column(nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private UUID programId;

    private UUID nominatedBy;
    private LocalDateTime nominationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NominationStatus status = NominationStatus.NOMINATED;

    private UUID managerId;
    private String managerComments;
    private LocalDateTime managerApprovedAt;

    private UUID lndId;
    private String lndComments;
    private LocalDateTime lndApprovedAt;

    private LocalDateTime enrollmentDate;
    private LocalDateTime completionDate;
    private BigDecimal score;
    private String certificateUrl;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
        if (nominationDate == null) nominationDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
