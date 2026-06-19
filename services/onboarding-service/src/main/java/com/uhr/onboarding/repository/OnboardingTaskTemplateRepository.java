package com.uhr.onboarding.repository;

import com.uhr.onboarding.entity.OnboardingTaskTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OnboardingTaskTemplateRepository extends JpaRepository<OnboardingTaskTemplate, UUID> {
    List<OnboardingTaskTemplate> findByCompanyIdAndIsActiveTrue(UUID companyId);
    List<OnboardingTaskTemplate> findByStageAndIsActiveTrue(String stage);
    List<OnboardingTaskTemplate> findByCompanyIdAndStageAndIsActiveTrue(UUID companyId, String stage);
}
