package com.uhr.employee.service;

import com.uhr.employee.entity.SuccessionCandidate;
import com.uhr.employee.entity.SuccessionPlan;
import com.uhr.employee.entity.SuccessionReviewHistory;
import com.uhr.employee.repository.SuccessionCandidateRepository;
import com.uhr.employee.repository.SuccessionPlanRepository;
import com.uhr.employee.repository.SuccessionReviewHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuccessionService {

    private final SuccessionPlanRepository planRepo;
    private final SuccessionCandidateRepository candidateRepo;
    private final SuccessionReviewHistoryRepository reviewRepo;

    @Value("${feature.succession.core:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    // ========== Plans ==========

    public List<SuccessionPlan> listPlans(UUID companyId) {
        if (!enabled) return List.of();
        return planRepo.findByCompanyId(companyId);
    }

    public SuccessionPlan getPlan(UUID id) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        return planRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Succession plan not found"));
    }

    @Transactional
    public SuccessionPlan createPlan(SuccessionPlan plan) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        plan.setStatus("DRAFT");
        plan.setIsActive(true);
        return planRepo.save(plan);
    }

    @Transactional
    public SuccessionPlan updatePlan(UUID id, SuccessionPlan patch) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        SuccessionPlan existing = getPlan(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getDepartmentId() != null) existing.setDepartmentId(patch.getDepartmentId());
        if (patch.getPositionId() != null) existing.setPositionId(patch.getPositionId());
        if (patch.getTargetEmployeeId() != null) existing.setTargetEmployeeId(patch.getTargetEmployeeId());
        if (patch.getEffectiveFrom() != null) existing.setEffectiveFrom(patch.getEffectiveFrom());
        if (patch.getEffectiveTo() != null) existing.setEffectiveTo(patch.getEffectiveTo());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(LocalDateTime.now());
        return planRepo.save(existing);
    }

    @Transactional
    public void deletePlan(UUID id) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        planRepo.deleteById(id);
    }

    // ========== Candidates ==========

    public List<SuccessionCandidate> listCandidates(UUID planId) {
        if (!enabled) return List.of();
        return candidateRepo.findByPlanId(planId);
    }

    public SuccessionCandidate getCandidate(UUID id) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        return candidateRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Succession candidate not found"));
    }

    @Transactional
    public SuccessionCandidate addCandidate(UUID planId, SuccessionCandidate candidate) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        SuccessionPlan plan = getPlan(planId);
        candidate.setPlanId(planId);
        candidate.setStatus("ACTIVE");
        candidate.setIsActive(true);
        if (candidate.getAssessedAt() == null) candidate.setAssessedAt(LocalDateTime.now());
        return candidateRepo.save(candidate);
    }

    @Transactional
    public SuccessionCandidate updateCandidate(UUID id, SuccessionCandidate patch) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        SuccessionCandidate existing = getCandidate(id);
        if (patch.getReadinessLevel() != null) existing.setReadinessLevel(patch.getReadinessLevel());
        if (patch.getPriorityOrder() != null) existing.setPriorityOrder(patch.getPriorityOrder());
        if (patch.getNotes() != null) existing.setNotes(patch.getNotes());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getAssessedBy() != null) existing.setAssessedBy(patch.getAssessedBy());
        existing.setAssessedAt(LocalDateTime.now());
        existing.setUpdatedAt(LocalDateTime.now());
        return candidateRepo.save(existing);
    }

    @Transactional
    public void removeCandidate(UUID id) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        candidateRepo.deleteById(id);
    }

    // ========== Reviews ==========

    public List<SuccessionReviewHistory> listReviews(UUID planId) {
        if (!enabled) return List.of();
        return reviewRepo.findByPlanIdOrderByCreatedAtDesc(planId);
    }

    @Transactional
    public SuccessionReviewHistory addReview(UUID planId, UUID reviewedBy,
                                              String action, String comments, String metadata) {
        if (!enabled) throw new RuntimeException("Succession feature is disabled");
        SuccessionReviewHistory review = new SuccessionReviewHistory();
        review.setPlanId(planId);
        review.setReviewedBy(reviewedBy);
        review.setAction(action);
        review.setComments(comments);
        review.setMetadata(metadata);
        return reviewRepo.save(review);
    }
}
