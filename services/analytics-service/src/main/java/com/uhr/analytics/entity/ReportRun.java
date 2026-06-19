package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "report_runs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportRun {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "template_id")
  private UUID templateId;

  @Column(name = "scheduled_id")
  private UUID scheduledId;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 30)
  private String status = "RUNNING"; // RUNNING, COMPLETED, FAILED

  @Column(length = 20)
  private String format = "CSV";

  @Column(name = "row_count")
  private Integer rowCount = 0;

  @Column(name = "file_path", length = 500)
  private String filePath;

  @Column(name = "file_size_bytes")
  private Long fileSizeBytes;

  @Column(name = "error_message", columnDefinition = "TEXT")
  private String errorMessage;

  @Column(name = "started_at")
  private Instant startedAt;

  @Column(name = "completed_at")
  private Instant completedAt;

  @Column(name = "triggered_by")
  private UUID triggeredBy;

  @PrePersist public void prePersist() { startedAt = Instant.now(); }
}
