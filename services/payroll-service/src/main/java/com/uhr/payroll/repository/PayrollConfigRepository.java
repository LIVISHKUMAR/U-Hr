package com.uhr.payroll.repository;

import com.uhr.payroll.entity.PayrollConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PayrollConfigRepository extends JpaRepository<PayrollConfig, UUID> {
    List<PayrollConfig> findByCompanyId(UUID companyId);
    
    Optional<PayrollConfig> findByCompanyIdAndIsActiveTrue(UUID companyId);
    
    Optional<PayrollConfig> findByCompanyIdAndConfigVersion(UUID companyId, String configVersion);
    
    @Query("SELECT pc FROM PayrollConfig pc WHERE pc.companyId = ?1 AND pc.isActive = true AND pc.effectiveFrom <= CURRENT_TIMESTAMP AND (pc.effectiveTo IS NULL OR pc.effectiveTo >= CURRENT_TIMESTAMP)")
    Optional<PayrollConfig> findActiveConfigForDate(UUID companyId);
    
    List<PayrollConfig> findByCompanyIdAndIsDraftTrue(UUID companyId);
}
