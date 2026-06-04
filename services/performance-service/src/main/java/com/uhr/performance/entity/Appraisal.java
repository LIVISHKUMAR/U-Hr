package com.uhr.performance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "appraisals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appraisal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID employeeId;

    private UUID appraisalCycleId;

    private Integer selfRating;

    private Integer managerRating;

    private Integer hrRating;

    private Integer finalRating;

    @Column(columnDefinition = "TEXT")
    private String selfComment;

    @Column(columnDefinition = "TEXT")
    private String managerComment;

    @Column(columnDefinition = "TEXT")
    private String hrComment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppraisalStatus status;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum AppraisalStatus {
        PENDING_SELF, PENDING_MANAGER, PENDING_HR, COMPLETED
    }
}