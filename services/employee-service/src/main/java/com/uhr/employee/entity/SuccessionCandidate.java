package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "succession_candidates")
public class SuccessionCandidate {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "plan_id", nullable = false)
  private UUID planId;

  @Column(name = "employee_id", nullable = false)
  private UUID employeeId;

  @Column(name = "readiness_level", length = 30)
  private String readinessLevel = "NOT_READY";

  @Column(name = "priority_order")
  private Integer priorityOrder;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @Column(length = 30)
  private String status = "ACTIVE";

  @Column(name = "assessed_by")
  private UUID assessedBy;

  @Column(name = "assessed_at")
  private LocalDateTime assessedAt;

  private Boolean isActive = true;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
