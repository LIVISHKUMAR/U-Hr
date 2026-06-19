package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scheduled_reports")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ScheduledReport {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "template_id", nullable = false)
  private UUID templateId;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(name = "schedule_cron", nullable = false, length = 100)
  private String scheduleCron; // e.g. "0 8 * * 1" = every Monday 8am

  @Column(name = "timezone", length = 80)
  private String timezone = "UTC";

  @Column(columnDefinition = "TEXT")
  private String recipients; // comma-separated emails

  @Column(length = 20)
  private String format = "CSV";

  private Boolean isActive = true;

  @Column(name = "last_run_at")
  private Instant lastRunAt;

  @Column(name = "next_run_at")
  private Instant nextRunAt;

  @Column(name = "last_status", length = 30)
  private String lastStatus;

  @Column(name = "last_error", columnDefinition = "TEXT")
  private String lastError;

  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
