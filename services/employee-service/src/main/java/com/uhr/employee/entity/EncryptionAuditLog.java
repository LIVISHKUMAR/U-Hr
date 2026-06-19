package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "encryption_audit_log")
public class EncryptionAuditLog {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "operation", nullable = false, length = 30)
  private String operation;

  @Column(name = "entity_type", length = 100)
  private String entityType;

  @Column(name = "entity_id")
  private UUID entityId;

  @Column(name = "field_name", length = 100)
  private String fieldName;

  @Column(name = "performed_by")
  private UUID performedBy;

  @Column(name = "status", length = 30)
  private String status = "SUCCESS";

  @Column(columnDefinition = "TEXT")
  private String details;

  private LocalDateTime createdAt;

  @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
