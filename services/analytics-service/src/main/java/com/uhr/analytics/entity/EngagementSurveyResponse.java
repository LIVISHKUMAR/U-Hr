package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "engagement_survey_responses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EngagementSurveyResponse {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "survey_id", nullable = false)
  private UUID surveyId;

  @Column(name = "employee_id", nullable = false)
  private UUID employeeId;

  @Column(name = "completed_at")
  private Instant completedAt;

  @Column(length = 30)
  private String status = "IN_PROGRESS";

  @Column(name = "time_spent_seconds")
  private Integer timeSpentSeconds;

  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
