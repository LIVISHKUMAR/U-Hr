package com.uhr.auth.repository;

import com.uhr.auth.entity.SsoProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SsoProviderRepository extends JpaRepository<SsoProvider, UUID> {
  List<SsoProvider> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<SsoProvider> findByIsActiveTrue();
  List<SsoProvider> findByDomainHint(String domainHint);
}
