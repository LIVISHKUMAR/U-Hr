package com.uhr.approval.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "approval_requests")
public class ApprovalRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String sourceService;

    @Column(nullable = false)
    private String entityType;

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false)
    private UUID requesterId;

    private String requesterName;

    private String requesterRole;

    @Column(nullable = false)
    private String workflowType;

    private Integer currentLevel = 0;

    private Integer totalLevels;

    private String status = "PENDING";

    private String priority = "NORMAL";

    private LocalDateTime submittedAt;

    private LocalDateTime completedAt;

    private String summary;
    private String payload;

    // Phase 1.5 additions
    private UUID finalDecisionBy;
    private LocalDateTime finalDecisionAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
        if (submittedAt == null) submittedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
