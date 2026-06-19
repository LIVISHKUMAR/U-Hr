package com.uhr.payroll.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
@Data @NoArgsConstructor @Entity @Table(name = "payroll_runs")
public class PayrollRun {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @Column(nullable = false) private UUID companyId;
  @Column(nullable = false) private UUID employeeId;
  @Column(nullable = false) private Integer month;
  @Column(nullable = false) private Integer year;
  private Double grossPay;
  private Double totalDeductions;
  private Double netPay;
  private Double pf;
  private Double esi;
  private Double tds;
  private Double professionalTax;
  private Double bonus;
  private Double arrears;
  private Double overtimePay;
  private Double loanRecovery;
  private Double eotmBonus;
  private String status;
  private LocalDate processedDate;
  private UUID processedBy;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
