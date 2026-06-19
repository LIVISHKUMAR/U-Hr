package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "employee_of_the_month", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"company_id", "award_month", "award_year"})
})
public class EmployeeOfTheMonth {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID companyId;

    @Column(nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private Integer awardMonth;

    @Column(nullable = false)
    private Integer awardYear;

    @Column(nullable = false, length = 20)
    private String bonusType; // FIXED, PERCENTAGE

    private Double bonusAmount;

    private Double bonusPercentage;

    @Column(nullable = false)
    private Double calculatedBonus;

    @Column(nullable = false)
    private Boolean isTaxable = true;

    private String reason;

    @Column(nullable = false)
    private UUID selectedBy;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, REVOKED

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
