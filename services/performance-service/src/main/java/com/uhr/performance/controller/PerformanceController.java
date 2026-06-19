package com.uhr.performance.controller;

import com.uhr.performance.entity.*;
import com.uhr.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService service;

    // --- Stats ---
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Map<String, Object>> getStats() { return ResponseEntity.ok(service.getStats()); }

    // --- Cycles ---
    @GetMapping("/cycles") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AppraisalCycle>> getAllCycles() { return ResponseEntity.ok(service.getAllCycles()); }
    @GetMapping("/cycles/{id}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AppraisalCycle> getCycle(@PathVariable UUID id) { return ResponseEntity.ok(service.getCycle(id)); }
    @PostMapping("/cycles") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<AppraisalCycle> createCycle(@RequestBody AppraisalCycle c) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createCycle(c)); }
    @PutMapping("/cycles/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<AppraisalCycle> updateCycle(@PathVariable UUID id, @RequestBody AppraisalCycle c) { return ResponseEntity.ok(service.updateCycle(id, c)); }
    @DeleteMapping("/cycles/{id}") @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCycle(@PathVariable UUID id) { service.deleteCycle(id); return ResponseEntity.noContent().build(); }

    // --- Goals ---
    @GetMapping("/goals") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Goal>> getAllGoals() { return ResponseEntity.ok(service.getAllGoals()); }
    @GetMapping("/goals/employee/{employeeId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Goal>> getGoalsByEmployee(@PathVariable UUID employeeId) { return ResponseEntity.ok(service.getGoalsByEmployee(employeeId)); }
    @GetMapping("/goals/cycle/{cycleId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Goal>> getGoalsByCycle(@PathVariable UUID cycleId) { return ResponseEntity.ok(service.getGoalsByCycle(cycleId)); }
    @GetMapping("/goals/{id}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Goal> getGoal(@PathVariable UUID id) { return ResponseEntity.ok(service.getGoal(id)); }
    @PostMapping("/goals") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Goal> createGoal(@RequestBody Goal g) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createGoal(g)); }
    @PutMapping("/goals/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Goal> updateGoal(@PathVariable UUID id, @RequestBody Goal g) { return ResponseEntity.ok(service.updateGoal(id, g)); }
    @DeleteMapping("/goals/{id}") @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteGoal(@PathVariable UUID id) { service.deleteGoal(id); return ResponseEntity.noContent().build(); }

    // --- Appraisals ---
    @GetMapping("/appraisals") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Appraisal>> getAllAppraisals() { return ResponseEntity.ok(service.getAllAppraisals()); }
    @GetMapping("/appraisals/employee/{employeeId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Appraisal>> getAppraisalsByEmployee(@PathVariable UUID employeeId) { return ResponseEntity.ok(service.getAppraisalsByEmployee(employeeId)); }
    @GetMapping("/appraisals/cycle/{cycleId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Appraisal>> getAppraisalsByCycle(@PathVariable UUID cycleId) { return ResponseEntity.ok(service.getAppraisalsByCycle(cycleId)); }
    @GetMapping("/appraisals/{id}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Appraisal> getAppraisal(@PathVariable UUID id) { return ResponseEntity.ok(service.getAppraisal(id)); }
    @PostMapping("/appraisals") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Appraisal> createAppraisal(@RequestBody Appraisal a) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createAppraisal(a)); }
    @PutMapping("/appraisals/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Appraisal> updateAppraisal(@PathVariable UUID id, @RequestBody Appraisal a) { return ResponseEntity.ok(service.updateAppraisal(id, a)); }
    @DeleteMapping("/appraisals/{id}") @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteAppraisal(@PathVariable UUID id) { service.deleteAppraisal(id); return ResponseEntity.noContent().build(); }
    @PostMapping("/appraisals/{id}/calculate") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Appraisal> calculateFinalRating(@PathVariable UUID id) { return ResponseEntity.ok(service.calculateFinalRating(id)); }

    // --- Feedback ---
    @GetMapping("/feedback/employee/{employeeId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PerformanceFeedback>> getFeedbackByEmployee(@PathVariable UUID employeeId) { return ResponseEntity.ok(service.getFeedbackByEmployee(employeeId)); }
    @GetMapping("/feedback/appraisal/{appraisalId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PerformanceFeedback>> getFeedbackByAppraisal(@PathVariable UUID appraisalId) { return ResponseEntity.ok(service.getFeedbackByAppraisal(appraisalId)); }
    @GetMapping("/feedback/cycle/{cycleId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PerformanceFeedback>> getFeedbackByCycle(@PathVariable UUID cycleId) { return ResponseEntity.ok(service.getFeedbackByCycle(cycleId)); }
    @GetMapping("/feedback/{id}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PerformanceFeedback> getFeedback(@PathVariable UUID id) { return ResponseEntity.ok(service.getFeedback(id)); }
    @PostMapping("/feedback") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PerformanceFeedback> submitFeedback(@RequestBody PerformanceFeedback fb) { return ResponseEntity.status(HttpStatus.CREATED).body(service.submitFeedback(fb)); }
    @DeleteMapping("/feedback/{id}") @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteFeedback(@PathVariable UUID id) { service.deleteFeedback(id); return ResponseEntity.noContent().build(); }
    @GetMapping("/feedback/summary") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getFeedbackSummary(@RequestParam UUID employeeId, @RequestParam UUID cycleId) { return ResponseEntity.ok(service.getFeedbackSummary(employeeId, cycleId)); }

    // --- Competencies ---
    @GetMapping("/competencies") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Competency>> getCompetencies(@RequestParam UUID companyId) { return ResponseEntity.ok(service.getCompetencies(companyId)); }
    @GetMapping("/competencies/{id}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Competency> getCompetency(@PathVariable UUID id) { return ResponseEntity.ok(service.getCompetency(id)); }
    @PostMapping("/competencies") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Competency> createCompetency(@RequestBody Competency c) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createCompetency(c)); }
    @PutMapping("/competencies/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Competency> updateCompetency(@PathVariable UUID id, @RequestBody Competency c) { return ResponseEntity.ok(service.updateCompetency(id, c)); }
    @DeleteMapping("/competencies/{id}") @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCompetency(@PathVariable UUID id) { service.deleteCompetency(id); return ResponseEntity.noContent().build(); }

    // --- Competency Assessments ---
    @GetMapping("/assessments/employee/{employeeId}") @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CompetencyAssessment>> getAssessmentsByEmployee(@PathVariable UUID employeeId) { return ResponseEntity.ok(service.getAssessmentsByEmployee(employeeId)); }
    @PostMapping("/assessments") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<CompetencyAssessment> createAssessment(@RequestBody CompetencyAssessment ca) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createAssessment(ca)); }
    @PutMapping("/assessments/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<CompetencyAssessment> updateAssessment(@PathVariable UUID id, @RequestBody CompetencyAssessment ca) { return ResponseEntity.ok(service.updateAssessment(id, ca)); }
    @DeleteMapping("/assessments/{id}") @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteAssessment(@PathVariable UUID id) { service.deleteAssessment(id); return ResponseEntity.noContent().build(); }
}
