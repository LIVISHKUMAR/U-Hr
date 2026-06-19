package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @Entity @Table(name = "webhook_subscriptions")
public class WebhookSubscription {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @Column(nullable = false) private UUID companyId;
  @Column(nullable = false, length = 500) private String url;
  @Column(nullable = false) private String eventTypes;
  private String secret;
  private Boolean isActive = true;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
