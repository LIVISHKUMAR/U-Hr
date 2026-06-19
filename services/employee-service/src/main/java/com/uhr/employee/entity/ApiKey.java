package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @NoArgsConstructor @Entity @Table(name = "api_keys")
public class ApiKey {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @Column(nullable = false) private UUID companyId;
  @Column(nullable = false, length = 200) private String name;
  @Column(nullable = false, length = 200) private String keyHash;
  @Column(nullable = false, length = 20) private String keyPrefix;
  private String scopes = "*";
  private Boolean isActive = true;
  private LocalDateTime expiresAt;
  private LocalDateTime lastUsedAt;
  private LocalDateTime createdAt;
  @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
}
