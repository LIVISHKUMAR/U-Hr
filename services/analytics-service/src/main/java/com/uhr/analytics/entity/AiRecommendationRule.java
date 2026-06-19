package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_recommendation_rules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiRecommendationRule {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(name = "rule_type", nullable = false, length = 60)
  private String ruleType;

  @Column(columnDefinition = "JSONB")
  private String conditions;

  @Column(columnDefinition = "JSONB")
  private String actions;

  @Column(name = "priority")
  private Integer priority = 0;

  @Column(name = "created_by", nullable = false)
  private UUID createdBy;

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
