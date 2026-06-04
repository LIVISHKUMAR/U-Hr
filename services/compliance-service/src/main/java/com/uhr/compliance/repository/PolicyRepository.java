package com.uhr.compliance.repository;

import com.uhr.compliance.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PolicyRepository extends JpaRepository<Policy, UUID> {
    List<Policy> findByCompanyId(UUID companyId);
    List<Policy> findByCategory(String category);
    List<Policy> findByIsMandatory(Boolean isMandatory);
}
