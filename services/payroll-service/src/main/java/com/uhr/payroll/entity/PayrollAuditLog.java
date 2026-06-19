package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "payroll_audit_logs")
public class PayrollAuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID companyId;

    @Column(nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private UUID payrollRunId;

    @Column(nullable = false, length = 100)
    private String componentCode;

    @Column(nullable = false, length = 50)
    private String componentType;

    @Column(nullable = false)
    private Double calculatedValue;

    @Column(columnDefinition = "TEXT")
    private String calculationDetails; // JSON: how the value was calculated

    private UUID appliedRuleId;

    private String appliedRuleName;

    @Column(nullable = false, length = 50)
    private String calculationMethod; // FIXED, PERCENTAGE, FORMULA, RULE_ENGINE

    @Column(nullable = false)
    private Integer month;

    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
