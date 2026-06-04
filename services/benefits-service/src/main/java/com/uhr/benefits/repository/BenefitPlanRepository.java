package com.uhr.benefits.repository;

import com.uhr.benefits.entity.BenefitPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BenefitPlanRepository extends JpaRepository<BenefitPlan, UUID> {
    List<BenefitPlan> findByCompanyId(UUID companyId);
    List<BenefitPlan> findByType(BenefitPlan.BenefitType type);
    List<BenefitPlan> findByIsActive(Boolean isActive);
}
