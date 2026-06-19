package com.uhr.analytics.controller;

import com.uhr.analytics.entity.EngagementSurvey;
import com.uhr.analytics.entity.EngagementSurveyAnswer;
import com.uhr.analytics.entity.EngagementSurveyQuestion;
import com.uhr.analytics.entity.EngagementSurveyResponse;
import com.uhr.analytics.service.EngagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/engagement")
@RequiredArgsConstructor
public class EngagementController {

    private final EngagementService service;

    // ========== Surveys ==========

    @GetMapping("/surveys")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<EngagementSurvey>> listSurveys(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.listSurveys(companyId));
    }

    @GetMapping("/surveys/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<EngagementSurvey> getSurvey(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getSurvey(id));
    }

    @PostMapping("/surveys")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<EngagementSurvey> createSurvey(@RequestBody EngagementSurvey survey) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createSurvey(survey));
    }

    @PutMapping("/surveys/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<EngagementSurvey> updateSurvey(
            @PathVariable UUID id, @RequestBody EngagementSurvey survey) {
        return ResponseEntity.ok(service.updateSurvey(id, survey));
    }

    @DeleteMapping("/surveys/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deleteSurvey(@PathVariable UUID id) {
        service.deleteSurvey(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/surveys/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<EngagementSurvey> activateSurvey(@PathVariable UUID id) {
        return ResponseEntity.ok(service.activateSurvey(id));
    }

    @PostMapping("/surveys/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<EngagementSurvey> closeSurvey(@PathVariable UUID id) {
        return ResponseEntity.ok(service.closeSurvey(id));
    }

    // ========== Questions ==========

    @GetMapping("/surveys/{surveyId}/questions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<EngagementSurveyQuestion>> listQuestions(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(service.listQuestions(surveyId));
    }

    @PostMapping("/surveys/{surveyId}/questions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<EngagementSurveyQuestion> createQuestion(
            @PathVariable UUID surveyId, @RequestBody EngagementSurveyQuestion question) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createQuestion(surveyId, question));
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<EngagementSurveyQuestion> updateQuestion(
            @PathVariable UUID id, @RequestBody EngagementSurveyQuestion question) {
        return ResponseEntity.ok(service.updateQuestion(id, question));
    }

    @DeleteMapping("/questions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID id) {
        service.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Responses ==========

    @GetMapping("/surveys/{surveyId}/responses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<EngagementSurveyResponse>> listResponses(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(service.listResponses(surveyId));
    }

    @PostMapping("/surveys/{surveyId}/respond")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EngagementSurveyResponse> submitResponse(
            @PathVariable UUID surveyId,
            @RequestParam UUID employeeId,
            @RequestBody List<EngagementSurveyAnswer> answers) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.submitResponse(surveyId, employeeId, answers));
    }

    @GetMapping("/surveys/{surveyId}/results")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> getResults(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(service.getResults(surveyId));
    }

    @GetMapping("/surveys/{surveyId}/analyze")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> analyzeSurvey(@PathVariable UUID surveyId) {
        return ResponseEntity.ok(service.analyzeSurvey(surveyId));
    }
}
