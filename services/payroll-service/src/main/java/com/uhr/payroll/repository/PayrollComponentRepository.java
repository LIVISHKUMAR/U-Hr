package com.uhr.payroll.repository;

import com.uhr.payroll.entity.PayrollComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PayrollComponentRepository extends JpaRepository<PayrollComponent, UUID> {
    List<PayrollComponent> findByConfigId(UUID configId);
    
    List<PayrollComponent> findByConfigIdAndIsActiveTrue(UUID configId);
    
    List<PayrollComponent> findByConfigIdAndComponentType(UUID configId, String componentType);
    
    Optional<PayrollComponent> findByConfigIdAndCode(UUID configId, String code);
    
    List<PayrollComponent> findByCompanyId(UUID companyId);
}
