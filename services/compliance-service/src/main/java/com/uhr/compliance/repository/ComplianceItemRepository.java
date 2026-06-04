package com.uhr.compliance.repository;

import com.uhr.compliance.entity.ComplianceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ComplianceItemRepository extends JpaRepository<ComplianceItem, UUID> {
    List<ComplianceItem> findByCompanyId(UUID companyId);
    List<ComplianceItem> findByType(ComplianceItem.ComplianceType type);
    List<ComplianceItem> findByStatus(ComplianceItem.ComplianceStatus status);
}
