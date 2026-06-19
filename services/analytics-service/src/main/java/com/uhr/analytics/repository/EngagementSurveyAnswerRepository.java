package com.uhr.analytics.repository;

import com.uhr.analytics.entity.EngagementSurveyAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EngagementSurveyAnswerRepository extends JpaRepository<EngagementSurveyAnswer, UUID> {
  List<EngagementSurveyAnswer> findByResponseId(UUID responseId);
  List<EngagementSurveyAnswer> findByQuestionId(UUID questionId);
}
