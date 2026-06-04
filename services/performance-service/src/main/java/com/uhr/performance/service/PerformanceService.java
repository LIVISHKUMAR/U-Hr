package com.uhr.performance.service;

import com.uhr.performance.entity.Appraisal;
import com.uhr.performance.entity.AppraisalCycle;
import com.uhr.performance.entity.Goal;
import com.uhr.performance.repository.AppraisalCycleRepository;
import com.uhr.performance.repository.AppraisalRepository;
import com.uhr.performance.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final AppraisalCycleRepository cycleRepository;
    private final GoalRepository goalRepository;
    private final AppraisalRepository appraisalRepository;

    public AppraisalCycle createCycle(AppraisalCycle cycle) {
        return cycleRepository.save(cycle);
    }

    public AppraisalCycle updateCycle(UUID id, AppraisalCycle cycle) {
        AppraisalCycle existing = cycleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AppraisalCycle not found with id: " + id));
        existing.setName(cycle.getName());
        existing.setStartDate(cycle.getStartDate());
        existing.setEndDate(cycle.getEndDate());
        existing.setReviewType(cycle.getReviewType());
        existing.setCompanyId(cycle.getCompanyId());
        existing.setStatus(cycle.getStatus());
        return cycleRepository.save(existing);
    }

    public void deleteCycle(UUID id) {
        cycleRepository.deleteById(id);
    }

    public AppraisalCycle getCycle(UUID id) {
        return cycleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AppraisalCycle not found with id: " + id));
    }

    public List<AppraisalCycle> getAllCycles() {
        return cycleRepository.findAll();
    }

    public Goal createGoal(Goal goal) {
        return goalRepository.save(goal);
    }

    public Goal updateGoal(UUID id, Goal goal) {
        Goal existing = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found with id: " + id));
        existing.setEmployeeId(goal.getEmployeeId());
        existing.setAppraisalCycleId(goal.getAppraisalCycleId());
        existing.setTitle(goal.getTitle());
        existing.setDescription(goal.getDescription());
        existing.setCategory(goal.getCategory());
        existing.setWeight(goal.getWeight());
        existing.setTargetValue(goal.getTargetValue());
        existing.setActualValue(goal.getActualValue());
        existing.setScore(goal.getScore());
        existing.setStatus(goal.getStatus());
        return goalRepository.save(existing);
    }

    public void deleteGoal(UUID id) {
        goalRepository.deleteById(id);
    }

    public Goal getGoal(UUID id) {
        return goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found with id: " + id));
    }

    public List<Goal> getAllGoals() {
        return goalRepository.findAll();
    }

    public Appraisal createAppraisal(Appraisal appraisal) {
        return appraisalRepository.save(appraisal);
    }

    public Appraisal updateAppraisal(UUID id, Appraisal appraisal) {
        Appraisal existing = appraisalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appraisal not found with id: " + id));
        existing.setEmployeeId(appraisal.getEmployeeId());
        existing.setAppraisalCycleId(appraisal.getAppraisalCycleId());
        existing.setSelfRating(appraisal.getSelfRating());
        existing.setManagerRating(appraisal.getManagerRating());
        existing.setHrRating(appraisal.getHrRating());
        existing.setSelfComment(appraisal.getSelfComment());
        existing.setManagerComment(appraisal.getManagerComment());
        existing.setHrComment(appraisal.getHrComment());
        existing.setStatus(appraisal.getStatus());
        return appraisalRepository.save(existing);
    }

    public void deleteAppraisal(UUID id) {
        appraisalRepository.deleteById(id);
    }

    public Appraisal getAppraisal(UUID id) {
        return appraisalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appraisal not found with id: " + id));
    }

    public List<Appraisal> getAllAppraisals() {
        return appraisalRepository.findAll();
    }

    public Appraisal calculateFinalRating(UUID id) {
        Appraisal appraisal = appraisalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appraisal not found with id: " + id));

        Integer self = appraisal.getSelfRating();
        Integer manager = appraisal.getManagerRating();
        Integer hr = appraisal.getHrRating();

        int count = 0;
        int sum = 0;

        if (self != null) {
            sum += self;
            count++;
        }
        if (manager != null) {
            sum += manager;
            count++;
        }
        if (hr != null) {
            sum += hr;
            count++;
        }

        if (count > 0) {
            appraisal.setFinalRating(sum / count);
        }

        if (appraisal.getSelfRating() != null && appraisal.getManagerRating() != null && appraisal.getHrRating() != null) {
            appraisal.setStatus(Appraisal.AppraisalStatus.COMPLETED);
        }

        return appraisalRepository.save(appraisal);
    }
}