package com.uhr.separation.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "final_settlements")
public class FinalSettlement {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID separationId;

    @Column(nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private UUID companyId;

    private LocalDate lastWorkingDay;

    private Integer noticePeriodDays;

    private Integer unpaidLeaveDays;

    private Double earnedLeaveEncashment;

    private Double gratuityAmount;

    private Double pfBalance;

    private Double bonusAmount;

    private Double deductions;

    private Double netAmount;

    private String status;

    private LocalDateTime calculatedAt;

    private LocalDateTime approvedAt;

    private LocalDateTime paidAt;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
        if (status == null) status = "DRAFT";
        if (noticePeriodDays == null) noticePeriodDays = 0;
        if (unpaidLeaveDays == null) unpaidLeaveDays = 0;
        if (earnedLeaveEncashment == null) earnedLeaveEncashment = 0.0;
        if (gratuityAmount == null) gratuityAmount = 0.0;
        if (pfBalance == null) pfBalance = 0.0;
        if (bonusAmount == null) bonusAmount = 0.0;
        if (deductions == null) deductions = 0.0;
        if (netAmount == null) netAmount = 0.0;
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
