package com.uhr.analytics.repository;

import com.uhr.analytics.entity.AiRecommendationRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AiRecommendationRuleRepository extends JpaRepository<AiRecommendationRule, UUID> {
  List<AiRecommendationRule> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<AiRecommendationRule> findByCompanyId(UUID companyId);
}
