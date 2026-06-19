package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "payroll_components")
public class PayrollComponent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID configId;

    @Column(nullable = false)
    private UUID companyId;

    @Column(nullable = false, length = 50)
    private String componentType; // EARNING, DEDUCTION, EMPLOYER_CONTRIBUTION

    @Column(nullable = false, length = 100)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    private String description;

    @Column(nullable = false, length = 50)
    private String calculationType; // FIXED, PERCENTAGE, FORMULA

    private Double fixedAmount;
    private Double percentage;
    private String formula; // JSON-based formula expression

    @Column(nullable = false)
    private Boolean isTaxable = true;

    @Column(nullable = false)
    private Boolean isStatutory = false;

    @Column(nullable = false)
    private Integer displayOrder = 0;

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
