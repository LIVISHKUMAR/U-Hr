package com.uhr.analytics.repository;

import com.uhr.analytics.entity.EngagementSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EngagementSurveyRepository extends JpaRepository<EngagementSurvey, UUID> {
  List<EngagementSurvey> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<EngagementSurvey> findByCompanyId(UUID companyId);
  List<EngagementSurvey> findByStatus(String status);
}
