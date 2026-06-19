package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "payroll_rules")
public class PayrollRule {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID configId;

    @Column(nullable = false)
    private UUID companyId;

    @Column(nullable = false, length = 100)
    private String ruleName;

    private String description;

    @Column(nullable = false, length = 50)
    private String ruleType; // CONDITION, FORMULA, OVERRIDE

    @Column(nullable = false, columnDefinition = "TEXT")
    private String condition; // JSON condition: {"field": "basicSalary", "operator": "GTE", "value": 50000}

    @Column(nullable = false, columnDefinition = "TEXT")
    private String action; // JSON action: {"type": "SET_COMPONENT", "componentCode": "HRA", "value": 0.4}

    @Column(nullable = false)
    private Integer priority = 100;

    @Column(nullable = false)
    private Boolean isActive = true;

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
