package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "country_tax_rules")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CountryTaxRule {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "profile_id", nullable = false)
  private UUID profileId;

  @Column(name = "country_code", nullable = false, length = 3)
  private String countryCode;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(name = "tax_type", nullable = false, length = 50)
  private String taxType;

  @Column(name = "year", nullable = false)
  private Integer year;

  @Column(name = "min_income")
  private Double minIncome;

  @Column(name = "max_income")
  private Double maxIncome;

  @Column(name = "rate_percent")
  private Double ratePercent;

  @Column(name = "fixed_amount")
  private Double fixedAmount;

  @Column(columnDefinition = "JSONB")
  private String brackets;

  @Column(columnDefinition = "JSONB")
  private String exemptions;

  @Column(length = 30)
  private String status = "ACTIVE";

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
