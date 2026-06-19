package com.uhr.approval.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "workflow_step_templates")
public class WorkflowStepTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "workflow_key", nullable = false)
    private String workflowKey;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "approver_role", nullable = false)
    private String approverRole;

    @Column(name = "approver_employee_id")
    private UUID approverEmployeeId;

    private String description;

    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = true;

    @Column(name = "sla_hours")
    private Integer slaHours;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
