package com.uhr.payroll.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "country_public_holidays")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CountryPublicHoliday {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "profile_id", nullable = false)
  private UUID profileId;

  @Column(name = "country_code", nullable = false, length = 3)
  private String countryCode;

  @Column(nullable = false, length = 200)
  private String name;

  @Column(nullable = false)
  private LocalDate date;

  @Column(length = 30)
  private String type = "PUBLIC";

  @Column(name = "is_recurring")
  private Boolean isRecurring = false;

  @Column(name = "is_optional")
  private Boolean isOptional = false;

  @Column(length = 50)
  private String region;

  private Boolean isActive = true;
  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
