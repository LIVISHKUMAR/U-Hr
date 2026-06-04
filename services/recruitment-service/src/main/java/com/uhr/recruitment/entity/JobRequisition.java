package com.uhr.recruitment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "job_requisitions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequisition {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String positionTitle;

    private UUID departmentId;

    @Column(nullable = false)
    private Integer vacancies;

    private String jobGrade;

    @Column(columnDefinition = "TEXT")
    private String skillsRequired;

    private BigDecimal budget;

    private LocalDate expectedJoiningDate;

    @Column(columnDefinition = "TEXT")
    private String justification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequisitionStatus status;

    private UUID approvedBy;

    private UUID companyId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum RequisitionStatus {
        DRAFT, PENDING_APPROVAL, APPROVED, REJECTED, FILLED, CLOSED
    }
}