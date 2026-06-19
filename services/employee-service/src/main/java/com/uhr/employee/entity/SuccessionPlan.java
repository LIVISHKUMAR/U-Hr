package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "succession_plans")
public class SuccessionPlan {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(name = "department_id")
  private UUID departmentId;

  @Column(name = "position_id")
  private UUID positionId;

  @Column(name = "target_employee_id")
  private UUID targetEmployeeId;

  @Column(length = 30)
  private String status = "DRAFT";

  @Column(name = "review_cycle_months")
  private Integer reviewCycleMonths = 12;

  @Column(name = "effective_from")
  private LocalDate effectiveFrom;

  @Column(name = "effective_to")
  private LocalDate effectiveTo;

  private Boolean isActive = true;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
