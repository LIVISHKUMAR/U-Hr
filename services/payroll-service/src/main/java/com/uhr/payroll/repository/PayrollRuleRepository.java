package com.uhr.payroll.repository;

import com.uhr.payroll.entity.PayrollRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PayrollRuleRepository extends JpaRepository<PayrollRule, UUID> {
    List<PayrollRule> findByConfigId(UUID configId);
    
    List<PayrollRule> findByConfigIdAndIsActiveTrue(UUID configId);
    
    List<PayrollRule> findByConfigIdAndIsActiveTrueOrderByPriorityAsc(UUID configId);
    
    List<PayrollRule> findByCompanyId(UUID companyId);
}
