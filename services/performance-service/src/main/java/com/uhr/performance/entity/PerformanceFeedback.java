package com.uhr.performance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "performance_feedback")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PerformanceFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID employeeId;

    private UUID appraisalId;

    private UUID cycleId;

    @Column(nullable = false)
    private UUID reviewerId;

    @Column(nullable = false)
    private String reviewerRole;

    private String relationship;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String improvements;

    @Column(columnDefinition = "TEXT")
    private String comments;

    private Integer rating;

    private LocalDateTime submittedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
