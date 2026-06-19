package com.uhr.leave.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "leave_accrual_ledger")
public class LeaveAccrualLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(name = "policy_id")
    private UUID policyId;

    @Column(name = "period_year", nullable = false)
    private Integer periodYear;

    @Column(name = "period_month")
    private Integer periodMonth;

    @Column(name = "accrual_type", nullable = false)
    private String accrualType;

    @Column(nullable = false)
    private BigDecimal days;

    @Column(name = "balance_after")
    private BigDecimal balanceAfter;

    private String reference;
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
