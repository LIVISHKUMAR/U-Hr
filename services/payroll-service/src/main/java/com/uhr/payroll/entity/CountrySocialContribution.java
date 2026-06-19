package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "country_social_contributions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CountrySocialContribution {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "profile_id", nullable = false)
  private UUID profileId;

  @Column(name = "country_code", nullable = false, length = 3)
  private String countryCode;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(name = "contribution_type", nullable = false, length = 50)
  private String contributionType;

  @Column(name = "year", nullable = false)
  private Integer year;

  @Column(name = "employee_rate_percent")
  private Double employeeRatePercent;

  @Column(name = "employer_rate_percent")
  private Double employerRatePercent;

  @Column(name = "max_ceiling")
  private Double maxCeiling;

  @Column(name = "min_ceiling")
  private Double minCeiling;

  @Column(columnDefinition = "JSONB")
  private String settings;

  @Column(length = 30)
  private String status = "ACTIVE";

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
