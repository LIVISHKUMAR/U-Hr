package com.uhr.payroll.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
@Data @NoArgsConstructor @Entity @Table(name = "salary_structures")
public class SalaryStructure {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @Column(nullable = false) private UUID employeeId;
  private Double basicSalary;
  private Double hra;
  private Double transportAllowance;
  private Double medicalAllowance;
  private Double specialAllowance;
  private Double performanceBonus;
  private Double overtimePay;
  private Double shiftAllowance;
  private Double otherAllowances;
  private Double providentFund;
  private Double esi;
  private Double professionalTax;
  private Double incomeTax;
  private Double loanRecovery;
  private Double advanceRecovery;
  private Double otherDeductions;
  private Double grossSalary;
  private Double netSalary;
  private LocalDate effectiveFrom;
  private LocalDate effectiveTo;
  private Boolean isActive = true;
  private UUID companyId;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
