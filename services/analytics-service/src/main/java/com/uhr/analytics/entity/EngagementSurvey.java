package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "engagement_surveys")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EngagementSurvey {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(length = 30)
  private String status = "DRAFT";

  @Column(name = "created_by", nullable = false)
  private UUID createdBy;

  @Column(name = "anonymous_responses")
  private Boolean anonymousResponses = true;

  @Column(name = "response_target_percent")
  private Integer responseTargetPercent;

  @Column(name = "opens_at")
  private Instant opensAt;

  @Column(name = "closes_at")
  private Instant closesAt;

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
