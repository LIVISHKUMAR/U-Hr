package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "report_templates")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportTemplate {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(name = "created_by", nullable = false)
  private UUID createdBy;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(name = "data_source", nullable = false, length = 60)
  private String dataSource; // employee, leave, attendance, payroll, performance, training

  @Column(columnDefinition = "JSONB")
  private String filters;

  @Column(columnDefinition = "JSONB")
  private String columns;

  @Column(name = "sort_by", length = 100)
  private String sortBy;

  @Column(name = "sort_order", length = 10)
  private String sortOrder = "ASC";

  private Boolean isActive = true;
  private Boolean isPublic = false;

  @Column(name = "last_run_at")
  private Instant lastRunAt;

  @Column(name = "run_count")
  private Integer runCount = 0;

  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
