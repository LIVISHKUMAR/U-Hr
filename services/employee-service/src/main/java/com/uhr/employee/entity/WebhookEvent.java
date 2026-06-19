package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @Entity @Table(name = "webhook_events")
public class WebhookEvent {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @Column(nullable = false) private UUID subscriptionId;
  @Column(nullable = false, length = 100) private String eventType;
  @Column(columnDefinition = "TEXT") private String payload;
  @Column(nullable = false) private String status = "PENDING";
  private Integer attempts = 0;
  private LocalDateTime lastAttemptAt;
  private Integer responseCode;
  @Column(columnDefinition = "TEXT") private String errorMessage;
  @Column(columnDefinition = "TEXT") private String lastError;
  private LocalDateTime createdAt;
  @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
