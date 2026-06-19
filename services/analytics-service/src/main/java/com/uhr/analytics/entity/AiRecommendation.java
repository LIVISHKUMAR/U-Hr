package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_recommendations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiRecommendation {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(name = "employee_id", nullable = false)
  private UUID employeeId;

  @Column(name = "rule_id", nullable = false)
  private UUID ruleId;

  @Column(name = "recommendation_type", nullable = false, length = 60)
  private String recommendationType;

  @Column(nullable = false, length = 200)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(columnDefinition = "JSONB")
  private String metadata;

  @Column(length = 30)
  private String status = "PENDING";

  @Column(name = "dismissed_at")
  private Instant dismissedAt;

  @Column(name = "acknowledged_at")
  private Instant acknowledgedAt;

  @Column(name = "expires_at")
  private Instant expiresAt;

  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
