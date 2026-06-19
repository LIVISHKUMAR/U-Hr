package com.uhr.analytics.repository;

import com.uhr.analytics.entity.EngagementSurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EngagementSurveyResponseRepository extends JpaRepository<EngagementSurveyResponse, UUID> {
  List<EngagementSurveyResponse> findBySurveyIdAndStatusOrderByCreatedAtDesc(UUID surveyId, String status);
  List<EngagementSurveyResponse> findBySurveyIdOrderByCreatedAtDesc(UUID surveyId);
  Optional<EngagementSurveyResponse> findBySurveyIdAndEmployeeId(UUID surveyId, UUID employeeId);
  long countBySurveyId(UUID surveyId);
  long countBySurveyIdAndStatus(UUID surveyId, String status);
}
