package com.uhr.leave.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "leave_policies")
public class LeavePolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "leave_type_id", nullable = false)
    private UUID leaveTypeId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "annual_entitlement", nullable = false)
    private BigDecimal annualEntitlement = BigDecimal.ZERO;

    @Column(name = "accrual_method", nullable = false)
    private String accrualMethod = "YEARLY";

    @Column(name = "accrual_frequency")
    private String accrualFrequency;

    @Column(name = "accrual_amount")
    private BigDecimal accrualAmount;

    @Column(name = "prorate_on_joining", nullable = false)
    private Boolean prorateOnJoining = true;

    @Column(name = "carry_forward_allowed", nullable = false)
    private Boolean carryForwardAllowed = false;

    @Column(name = "max_carry_forward_days")
    private BigDecimal maxCarryForwardDays;

    @Column(name = "carry_forward_expiry_months")
    private Integer carryForwardExpiryMonths;

    @Column(name = "encashment_allowed", nullable = false)
    private Boolean encashmentAllowed = false;

    @Column(name = "max_encashment_days")
    private BigDecimal maxEncashmentDays;

    @Column(name = "min_days_per_request")
    private BigDecimal minDaysPerRequest;

    @Column(name = "max_days_per_request")
    private BigDecimal maxDaysPerRequest;

    @Column(name = "max_consecutive_days")
    private BigDecimal maxConsecutiveDays;

    @Column(name = "advance_notice_days")
    private Integer advanceNoticeDays;

    @Column(name = "requires_document", nullable = false)
    private Boolean requiresDocument = false;

    @Column(name = "document_required_after_days")
    private BigDecimal documentRequiredAfterDays;

    @Column(name = "applicable_gender")
    private String applicableGender;

    @Column(name = "applicable_employment_types")
    private String applicableEmploymentTypes;

    @Column(name = "applicable_after_probation", nullable = false)
    private Boolean applicableAfterProbation = false;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
