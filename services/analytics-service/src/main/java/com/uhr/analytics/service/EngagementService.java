package com.uhr.analytics.service;

import com.uhr.analytics.entity.EngagementSurvey;
import com.uhr.analytics.entity.EngagementSurveyAnswer;
import com.uhr.analytics.entity.EngagementSurveyQuestion;
import com.uhr.analytics.entity.EngagementSurveyResponse;
import com.uhr.analytics.repository.EngagementSurveyAnswerRepository;
import com.uhr.analytics.repository.EngagementSurveyQuestionRepository;
import com.uhr.analytics.repository.EngagementSurveyResponseRepository;
import com.uhr.analytics.repository.EngagementSurveyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class EngagementService {

    private final EngagementSurveyRepository surveyRepo;
    private final EngagementSurveyQuestionRepository questionRepo;
    private final EngagementSurveyResponseRepository responseRepo;
    private final EngagementSurveyAnswerRepository answerRepo;

    @Value("${feature.engagement.surveys:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    // ========== Surveys ==========

    public List<EngagementSurvey> listSurveys(UUID companyId) {
        if (!enabled) return List.of();
        return surveyRepo.findByCompanyId(companyId);
    }

    public EngagementSurvey getSurvey(UUID id) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        return surveyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Survey not found"));
    }

    @Transactional
    public EngagementSurvey createSurvey(EngagementSurvey survey) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        survey.setStatus("DRAFT");
        survey.setIsActive(true);
        return surveyRepo.save(survey);
    }

    @Transactional
    public EngagementSurvey updateSurvey(UUID id, EngagementSurvey patch) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        EngagementSurvey existing = getSurvey(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getAnonymousResponses() != null) existing.setAnonymousResponses(patch.getAnonymousResponses());
        if (patch.getResponseTargetPercent() != null) existing.setResponseTargetPercent(patch.getResponseTargetPercent());
        if (patch.getOpensAt() != null) existing.setOpensAt(patch.getOpensAt());
        if (patch.getClosesAt() != null) existing.setClosesAt(patch.getClosesAt());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return surveyRepo.save(existing);
    }

    @Transactional
    public void deleteSurvey(UUID id) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        surveyRepo.deleteById(id);
    }

    @Transactional
    public EngagementSurvey activateSurvey(UUID id) {
        EngagementSurvey survey = getSurvey(id);
        survey.setStatus("ACTIVE");
        survey.setOpensAt(Instant.now());
        survey.setUpdatedAt(Instant.now());
        return surveyRepo.save(survey);
    }

    @Transactional
    public EngagementSurvey closeSurvey(UUID id) {
        EngagementSurvey survey = getSurvey(id);
        survey.setStatus("CLOSED");
        survey.setClosesAt(Instant.now());
        survey.setUpdatedAt(Instant.now());
        return surveyRepo.save(survey);
    }

    // ========== Questions ==========

    public List<EngagementSurveyQuestion> listQuestions(UUID surveyId) {
        if (!enabled) return List.of();
        return questionRepo.findBySurveyIdAndIsActiveTrueOrderByDisplayOrderAsc(surveyId);
    }

    public EngagementSurveyQuestion getQuestion(UUID id) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        return questionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }

    @Transactional
    public EngagementSurveyQuestion createQuestion(UUID surveyId, EngagementSurveyQuestion question) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        question.setSurveyId(surveyId);
        question.setIsActive(true);
        return questionRepo.save(question);
    }

    @Transactional
    public EngagementSurveyQuestion updateQuestion(UUID id, EngagementSurveyQuestion patch) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        EngagementSurveyQuestion existing = getQuestion(id);
        if (patch.getQuestionText() != null) existing.setQuestionText(patch.getQuestionText());
        if (patch.getQuestionType() != null) existing.setQuestionType(patch.getQuestionType());
        if (patch.getOptions() != null) existing.setOptions(patch.getOptions());
        if (patch.getDisplayOrder() != null) existing.setDisplayOrder(patch.getDisplayOrder());
        if (patch.getIsRequired() != null) existing.setIsRequired(patch.getIsRequired());
        if (patch.getSectionName() != null) existing.setSectionName(patch.getSectionName());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return questionRepo.save(existing);
    }

    @Transactional
    public void deleteQuestion(UUID id) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        questionRepo.deleteById(id);
    }

    // ========== Responses ==========

    public List<EngagementSurveyResponse> listResponses(UUID surveyId) {
        if (!enabled) return List.of();
        return responseRepo.findBySurveyIdOrderByCreatedAtDesc(surveyId);
    }

    public EngagementSurveyResponse getResponse(UUID id) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        return responseRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));
    }

    @Transactional
    public EngagementSurveyResponse submitResponse(UUID surveyId, UUID employeeId,
                                                     List<EngagementSurveyAnswer> answers) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");

        Optional<EngagementSurveyResponse> existing =
                responseRepo.findBySurveyIdAndEmployeeId(surveyId, employeeId);
        EngagementSurveyResponse response;
        if (existing.isPresent()) {
            response = existing.get();
            answerRepo.deleteAll(answerRepo.findByResponseId(response.getId()));
        } else {
            response = new EngagementSurveyResponse();
            response.setSurveyId(surveyId);
            response.setEmployeeId(employeeId);
        }

        response.setStatus("COMPLETED");
        response.setCompletedAt(Instant.now());
        EngagementSurveyResponse savedResponse = responseRepo.save(response);

        for (EngagementSurveyAnswer answer : answers) {
            answer.setResponseId(savedResponse.getId());
            answerRepo.save(answer);
        }
        return savedResponse;
    }

    public Map<String, Object> getResults(UUID surveyId) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");

        Map<String, Object> results = new LinkedHashMap<>();
        EngagementSurvey survey = getSurvey(surveyId);
        results.put("survey", survey);

        long totalResponses = responseRepo.countBySurveyId(surveyId);
        long completedResponses = responseRepo.countBySurveyIdAndStatus(surveyId, "COMPLETED");
        results.put("totalResponses", totalResponses);
        results.put("completedResponses", completedResponses);
        results.put("responseRate", totalResponses > 0 ?
                (double) completedResponses / totalResponses * 100 : 0);

        List<EngagementSurveyQuestion> questions = listQuestions(surveyId);
        List<Map<String, Object>> questionResults = new ArrayList<>();
        for (EngagementSurveyQuestion q : questions) {
            Map<String, Object> qResult = new LinkedHashMap<>();
            qResult.put("questionId", q.getId());
            qResult.put("questionText", q.getQuestionText());
            qResult.put("questionType", q.getQuestionType());
            List<EngagementSurveyAnswer> allAnswers = answerRepo.findByQuestionId(q.getId());
            qResult.put("totalAnswers", allAnswers.size());
            questionResults.add(qResult);
        }
        results.put("questionResults", questionResults);

        return results;
    }

    public Map<String, Object> analyzeSurvey(UUID surveyId) {
        if (!enabled) throw new RuntimeException("Engagement feature is disabled");
        return getResults(surveyId);
    }
}
