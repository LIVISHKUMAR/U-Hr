package com.uhr.analytics.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "engagement_survey_answers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EngagementSurveyAnswer {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "response_id", nullable = false)
  private UUID responseId;

  @Column(name = "question_id", nullable = false)
  private UUID questionId;

  @Column(columnDefinition = "TEXT")
  private String answerText;

  @Column(name = "answer_numeric")
  private Double answerNumeric;

  @Column(name = "answer_option_index")
  private Integer answerOptionIndex;

  @Column(columnDefinition = "JSONB")
  private String answerJson;

  private Instant createdAt;

  @PrePersist public void prePersist() { createdAt = Instant.now(); }
}
