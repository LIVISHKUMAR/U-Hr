package com.uhr.analytics.repository;

import com.uhr.analytics.entity.EngagementSurveyQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EngagementSurveyQuestionRepository extends JpaRepository<EngagementSurveyQuestion, UUID> {
  List<EngagementSurveyQuestion> findBySurveyIdAndIsActiveTrueOrderByDisplayOrderAsc(UUID surveyId);
  List<EngagementSurveyQuestion> findBySurveyIdOrderByDisplayOrderAsc(UUID surveyId);
}
