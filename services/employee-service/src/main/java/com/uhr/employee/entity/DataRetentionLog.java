package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "data_retention_logs")
public class DataRetentionLog {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "policy_id", nullable = false)
  private UUID policyId;

  @Column(name = "table_name", nullable = false, length = 100)
  private String tableName;

  @Column(name = "action", nullable = false, length = 30)
  private String action;

  @Column(name = "records_affected", nullable = false)
  private Long recordsAffected;

  @Column(columnDefinition = "TEXT")
  private String details;

  @Column(length = 30)
  private String status = "COMPLETED";

  private LocalDateTime createdAt;

  @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
