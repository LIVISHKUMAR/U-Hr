package com.uhr.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_mfa")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserMfa {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "user_id", nullable = false, unique = true)
  private UUID userId;

  @Column(name = "mfa_type", nullable = false, length = 30)
  private String mfaType; // TOTP | SMS | EMAIL

  @Column(name = "totp_secret", length = 200)
  private String totpSecret;

  @Column(name = "totp_issuer", length = 100)
  private String totpIssuer; // "U Hr"

  @Column(name = "totp_account", length = 200)
  private String totpAccount; // user email or username

  @Column(name = "is_enabled", nullable = false)
  private Boolean isEnabled = false;

  @Column(name = "is_verified", nullable = false)
  private Boolean isVerified = false;

  @Column(name = "backup_codes", columnDefinition = "TEXT")
  private String backupCodes; // comma-separated hashed codes

  @Column(name = "last_used_at")
  private Instant lastUsedAt;

  @Column(name = "failed_attempts", nullable = false)
  private Integer failedAttempts = 0;

  @Column(name = "locked_until")
  private Instant lockedUntil;

  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
