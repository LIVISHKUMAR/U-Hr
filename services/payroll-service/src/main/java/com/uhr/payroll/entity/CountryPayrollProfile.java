package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "country_payroll_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CountryPayrollProfile {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(name = "country_code", nullable = false, length = 3)
  private String countryCode;

  @Column(name = "country_name", nullable = false, length = 100)
  private String countryName;

  @Column(name = "currency_code", nullable = false, length = 3)
  private String currencyCode;

  @Column(name = "pay_frequency", length = 20)
  private String payFrequency = "MONTHLY";

  @Column(name = "fiscal_year_start_month")
  private Integer fiscalYearStartMonth = 1;

  @Column(name = "fiscal_year_start_day")
  private Integer fiscalYearStartDay = 1;

  @Column(columnDefinition = "JSONB")
  private String settings;

  @Column(name = "tax_system", length = 50)
  private String taxSystem;

  @Column(name = "min_wage_amount")
  private Double minWageAmount;

  @Column(name = "min_wage_type", length = 20)
  private String minWageType;

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
