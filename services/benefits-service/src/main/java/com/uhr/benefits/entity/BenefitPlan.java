package com.uhr.benefits.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "benefit_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BenefitPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitType type;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 12, scale = 2)
    private BigDecimal coverageAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal employerContribution;

    @Column(precision = 12, scale = 2)
    private BigDecimal employeeContribution;

    private LocalDate enrollmentStartDate;
    private LocalDate enrollmentEndDate;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(nullable = false)
    private UUID companyId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum BenefitType {
        INSURANCE, RETIREMENT, WELLNESS, FLEX
    }
}
