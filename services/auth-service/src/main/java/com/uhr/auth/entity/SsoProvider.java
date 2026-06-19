package com.uhr.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sso_providers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SsoProvider {
  @Id @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "company_id", nullable = false)
  private UUID companyId;

  @Column(nullable = false, length = 80)
  private String name;

  @Column(nullable = false, length = 20)
  private String protocol; // SAML | OIDC

  @Column(name = "client_id", length = 300)
  private String clientId;

  @Column(name = "client_secret", length = 500)
  private String clientSecret;

  @Column(name = "metadata_url", length = 500)
  private String metadataUrl;

  @Column(name = "authorization_url", length = 500)
  private String authorizationUrl;

  @Column(name = "token_url", length = 500)
  private String tokenUrl;

  @Column(name = "userinfo_url", length = 500)
  private String userinfoUrl;

  @Column(name = "issuer", length = 300)
  private String issuer;

  @Column(name = "redirect_uri", length = 500)
  private String redirectUri;

  @Column(name = "certificate", columnDefinition = "TEXT")
  private String certificate;

  @Column(name = "domain_hint", length = 200)
  private String domainHint;

  @Column(nullable = false)
  private Boolean isActive = true;

  @Column(name = "allow_idp_initiated", nullable = false)
  private Boolean allowIdpInitiated = false;

  private Instant createdAt;
  private Instant updatedAt;

  @PrePersist public void prePersist() { Instant now = Instant.now(); createdAt = updatedAt = now; }
  @PreUpdate public void preUpdate() { updatedAt = Instant.now(); }
}
