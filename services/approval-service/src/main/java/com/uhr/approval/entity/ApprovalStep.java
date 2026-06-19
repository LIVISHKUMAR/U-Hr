package com.uhr.approval.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "approval_steps")
public class ApprovalStep {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID approvalRequestId;

    @Column(nullable = false)
    private Integer stepNumber;

    @Column(nullable = false)
    private String approverRole;

    private String approverId;

    private String approverName;

    private String decision;

    private String comments;

    private LocalDateTime decidedAt;

    private LocalDateTime dueDate;

    private String status = "PENDING";

    // Phase 1.5 additions
    private UUID assignedToUserId;
    private UUID delegatedFromUserId;
    private Integer escalationLevel = 0;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
