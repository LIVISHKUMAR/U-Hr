package com.uhr.employee.repository;

import com.uhr.employee.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
  List<ApiKey> findByCompanyIdAndIsActiveTrue(UUID companyId);
  Optional<ApiKey> findByKeyPrefixAndIsActiveTrue(String keyPrefix);
  Optional<ApiKey> findByKeyHash(String keyHash);
  boolean existsByKeyHash(String keyHash);
}
