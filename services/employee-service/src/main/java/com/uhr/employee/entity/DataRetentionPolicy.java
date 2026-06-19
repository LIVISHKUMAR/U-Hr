package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "data_retention_policies")
public class DataRetentionPolicy {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(name = "table_name", nullable = false, length = 100)
  private String tableName;

  @Column(name = "retention_days", nullable = false)
  private Integer retentionDays;

  @Column(length = 30)
  private String action = "ARCHIVE";

  @Column(length = 30)
  private String status = "ACTIVE";

  @Column(name = "date_column", length = 100)
  private String dateColumn = "created_at";

  @Column(name = "archive_table", length = 100)
  private String archiveTable;

  @Column(name = "last_purge_at")
  private LocalDateTime lastPurgeAt;

  @Column(name = "last_purge_count")
  private Long lastPurgeCount;

  private Boolean isActive = true;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
