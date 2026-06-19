package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "engagement_survey_questions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EngagementSurveyQuestion {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "survey_id", nullable = false)
  private UUID surveyId;

  @Column(nullable = false, length = 500)
  private String questionText;

  @Column(name = "question_type", nullable = false, length = 30)
  private String questionType;

  @Column(columnDefinition = "JSONB")
  private String options;

  @Column(name = "display_order")
  private Integer displayOrder;

  @Column(name = "is_required")
  private Boolean isRequired = true;

  @Column(name = "section_name", length = 100)
  private String sectionName;

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
