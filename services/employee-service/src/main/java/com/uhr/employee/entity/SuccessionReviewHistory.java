package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "succession_review_history")
public class SuccessionReviewHistory {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "plan_id", nullable = false)
  private UUID planId;

  @Column(name = "candidate_id")
  private UUID candidateId;

  @Column(name = "reviewed_by", nullable = false)
  private UUID reviewedBy;

  @Column(length = 30)
  private String action;

  @Column(columnDefinition = "TEXT")
  private String comments;

  @Column(columnDefinition = "JSONB")
  private String metadata;

  private LocalDateTime createdAt;

  @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
