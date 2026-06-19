package com.uhr.performance.service;

import com.uhr.performance.entity.*;
import com.uhr.performance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final AppraisalCycleRepository cycleRepo;
    private final GoalRepository goalRepo;
    private final AppraisalRepository appraisalRepo;
    private final PerformanceFeedbackRepository feedbackRepo;
    private final CompetencyRepository competencyRepo;
    private final CompetencyAssessmentRepository caRepo;

    // --- Cycles ---
    public List<AppraisalCycle> getAllCycles() { return cycleRepo.findAll(); }
    public AppraisalCycle getCycle(UUID id) { return cycleRepo.findById(id).orElseThrow(() -> new RuntimeException("Cycle not found")); }
    @Transactional public AppraisalCycle createCycle(AppraisalCycle c) { return cycleRepo.save(c); }
    @Transactional public AppraisalCycle updateCycle(UUID id, AppraisalCycle u) {
        AppraisalCycle c = getCycle(id);
        if (u.getName() != null) c.setName(u.getName());
        if (u.getStartDate() != null) c.setStartDate(u.getStartDate());
        if (u.getEndDate() != null) c.setEndDate(u.getEndDate());
        if (u.getReviewType() != null) c.setReviewType(u.getReviewType());
        if (u.getStatus() != null) c.setStatus(u.getStatus());
        return cycleRepo.save(c);
    }
    @Transactional public void deleteCycle(UUID id) { cycleRepo.deleteById(id); }

    // --- Goals ---
    public List<Goal> getAllGoals() { return goalRepo.findAll(); }
    public List<Goal> getGoalsByEmployee(UUID employeeId) { return goalRepo.findAll().stream().filter(g -> g.getEmployeeId().equals(employeeId)).toList(); }
    public List<Goal> getGoalsByCycle(UUID cycleId) { return goalRepo.findAll().stream().filter(g -> cycleId.equals(g.getAppraisalCycleId())).toList(); }
    public Goal getGoal(UUID id) { return goalRepo.findById(id).orElseThrow(() -> new RuntimeException("Goal not found")); }
    @Transactional public Goal createGoal(Goal g) { return goalRepo.save(g); }
    @Transactional public Goal updateGoal(UUID id, Goal u) {
        Goal g = getGoal(id);
        if (u.getTitle() != null) g.setTitle(u.getTitle());
        if (u.getDescription() != null) g.setDescription(u.getDescription());
        if (u.getCategory() != null) g.setCategory(u.getCategory());
        if (u.getWeight() != null) g.setWeight(u.getWeight());
        if (u.getTargetValue() != null) g.setTargetValue(u.getTargetValue());
        if (u.getActualValue() != null) g.setActualValue(u.getActualValue());
        if (u.getScore() != null) g.setScore(u.getScore());
        if (u.getStatus() != null) g.setStatus(u.getStatus());
        return goalRepo.save(g);
    }
    @Transactional public void deleteGoal(UUID id) { goalRepo.deleteById(id); }

    // --- Appraisals ---
    public List<Appraisal> getAllAppraisals() { return appraisalRepo.findAll(); }
    public List<Appraisal> getAppraisalsByEmployee(UUID employeeId) { return appraisalRepo.findAll().stream().filter(a -> a.getEmployeeId().equals(employeeId)).toList(); }
    public List<Appraisal> getAppraisalsByCycle(UUID cycleId) { return appraisalRepo.findAll().stream().filter(a -> cycleId.equals(a.getAppraisalCycleId())).toList(); }
    public Appraisal getAppraisal(UUID id) { return appraisalRepo.findById(id).orElseThrow(() -> new RuntimeException("Appraisal not found")); }
    @Transactional public Appraisal createAppraisal(Appraisal a) { return appraisalRepo.save(a); }
    @Transactional public Appraisal updateAppraisal(UUID id, Appraisal u) {
        Appraisal a = getAppraisal(id);
        if (u.getSelfRating() != null) a.setSelfRating(u.getSelfRating());
        if (u.getManagerRating() != null) a.setManagerRating(u.getManagerRating());
        if (u.getHrRating() != null) a.setHrRating(u.getHrRating());
        if (u.getSelfComment() != null) a.setSelfComment(u.getSelfComment());
        if (u.getManagerComment() != null) a.setManagerComment(u.getManagerComment());
        if (u.getHrComment() != null) a.setHrComment(u.getHrComment());
        if (u.getStatus() != null) a.setStatus(u.getStatus());
        return appraisalRepo.save(a);
    }
    @Transactional public void deleteAppraisal(UUID id) { appraisalRepo.deleteById(id); }

    @Transactional
    public Appraisal calculateFinalRating(UUID id) {
        Appraisal a = getAppraisal(id);
        int count = 0, sum = 0;
        if (a.getSelfRating() != null) { sum += a.getSelfRating(); count++; }
        if (a.getManagerRating() != null) { sum += a.getManagerRating(); count++; }
        if (a.getHrRating() != null) { sum += a.getHrRating(); count++; }
        if (count > 0) a.setFinalRating(sum / count);
        if (a.getSelfRating() != null && a.getManagerRating() != null && a.getHrRating() != null)
            a.setStatus(Appraisal.AppraisalStatus.COMPLETED);
        return appraisalRepo.save(a);
    }

    // --- Feedback ---
    public List<PerformanceFeedback> getFeedbackByEmployee(UUID employeeId) { return feedbackRepo.findByEmployeeId(employeeId); }
    public List<PerformanceFeedback> getFeedbackByAppraisal(UUID appraisalId) { return feedbackRepo.findByAppraisalId(appraisalId); }
    public List<PerformanceFeedback> getFeedbackByCycle(UUID cycleId) { return feedbackRepo.findByCycleId(cycleId); }
    public PerformanceFeedback getFeedback(UUID id) { return feedbackRepo.findById(id).orElseThrow(() -> new RuntimeException("Feedback not found")); }
    @Transactional public PerformanceFeedback submitFeedback(PerformanceFeedback fb) {
        if (fb.getSubmittedAt() == null) fb.setSubmittedAt(LocalDateTime.now());
        return feedbackRepo.save(fb);
    }
    @Transactional public void deleteFeedback(UUID id) { feedbackRepo.deleteById(id); }

    public Map<String, Object> getFeedbackSummary(UUID employeeId, UUID cycleId) {
        List<PerformanceFeedback> feedbacks = feedbackRepo.findByEmployeeIdAndCycleId(employeeId, cycleId);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", feedbacks.size());
        Map<String, List<PerformanceFeedback>> byRole = new LinkedHashMap<>();
        feedbacks.forEach(fb -> byRole.computeIfAbsent(fb.getRelationship(), k -> new ArrayList<>()).add(fb));
        Map<String, Double> avgByRole = new LinkedHashMap<>();
        byRole.forEach((role, list) -> {
            double avg = list.stream().filter(f -> f.getRating() != null).mapToInt(PerformanceFeedback::getRating).average().orElse(0);
            avgByRole.put(role, Math.round(avg * 10.0) / 10.0);
        });
        summary.put("byRelationship", avgByRole);
        summary.put("overallAvg", feedbacks.stream().filter(f -> f.getRating() != null).mapToInt(PerformanceFeedback::getRating).average().orElse(0));
        return summary;
    }

    // --- Competencies ---
    public List<Competency> getCompetencies(UUID companyId) { return competencyRepo.findByCompanyIdAndIsActiveTrue(companyId); }
    public Competency getCompetency(UUID id) { return competencyRepo.findById(id).orElseThrow(() -> new RuntimeException("Competency not found")); }
    @Transactional public Competency createCompetency(Competency c) { return competencyRepo.save(c); }
    @Transactional public Competency updateCompetency(UUID id, Competency u) {
        Competency c = getCompetency(id);
        if (u.getName() != null) c.setName(u.getName());
        if (u.getDescription() != null) c.setDescription(u.getDescription());
        if (u.getCategory() != null) c.setCategory(u.getCategory());
        if (u.getIsActive() != null) c.setIsActive(u.getIsActive());
        return competencyRepo.save(c);
    }
    @Transactional public void deleteCompetency(UUID id) { competencyRepo.deleteById(id); }

    // --- Competency Assessments ---
    public List<CompetencyAssessment> getAssessmentsByEmployee(UUID employeeId) { return caRepo.findByEmployeeId(employeeId); }
    public List<CompetencyAssessment> getAssessmentsByEmployeeAndCycle(UUID employeeId, UUID cycleId) { return caRepo.findByEmployeeIdAndCycleId(employeeId, cycleId); }
    @Transactional public CompetencyAssessment createAssessment(CompetencyAssessment ca) { return caRepo.save(ca); }
    @Transactional public CompetencyAssessment updateAssessment(UUID id, CompetencyAssessment u) {
        CompetencyAssessment ca = caRepo.findById(id).orElseThrow(() -> new RuntimeException("Assessment not found"));
        if (u.getSelfRating() != null) ca.setSelfRating(u.getSelfRating());
        if (u.getManagerRating() != null) ca.setManagerRating(u.getManagerRating());
        if (u.getComments() != null) ca.setComments(u.getComments());
        return caRepo.save(ca);
    }
    @Transactional public void deleteAssessment(UUID id) { caRepo.deleteById(id); }

    // --- Stats ---
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        List<Goal> goals = goalRepo.findAll();
        stats.put("totalGoals", goals.size());
        stats.put("goalsAchieved", goals.stream().filter(g -> "ACHIEVED".equals(g.getStatus().name())).count());
        stats.put("goalsInProgress", goals.stream().filter(g -> "IN_PROGRESS".equals(g.getStatus().name())).count());
        stats.put("goalsDraft", goals.stream().filter(g -> "DRAFT".equals(g.getStatus().name())).count());
        List<Appraisal> appraisals = appraisalRepo.findAll();
        stats.put("totalAppraisals", appraisals.size());
        stats.put("completedAppraisals", appraisals.stream().filter(a -> "COMPLETED".equals(a.getStatus().name())).count());
        stats.put("pendingSelf", appraisals.stream().filter(a -> "PENDING_SELF".equals(a.getStatus().name())).count());
        stats.put("pendingManager", appraisals.stream().filter(a -> "PENDING_MANAGER".equals(a.getStatus().name())).count());
        stats.put("pendingHr", appraisals.stream().filter(a -> "PENDING_HR".equals(a.getStatus().name())).count());
        double avgFinal = appraisals.stream().filter(a -> a.getFinalRating() != null).mapToInt(Appraisal::getFinalRating).average().orElse(0);
        stats.put("avgFinalRating", Math.round(avgFinal * 10.0) / 10.0);
        return stats;
    }
}
