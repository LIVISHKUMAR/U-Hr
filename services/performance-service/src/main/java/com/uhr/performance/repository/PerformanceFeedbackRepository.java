package com.uhr.performance.repository;

import com.uhr.performance.entity.PerformanceFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PerformanceFeedbackRepository extends JpaRepository<PerformanceFeedback, UUID> {
    List<PerformanceFeedback> findByEmployeeId(UUID employeeId);
    List<PerformanceFeedback> findByAppraisalId(UUID appraisalId);
    List<PerformanceFeedback> findByCycleId(UUID cycleId);
    List<PerformanceFeedback> findByEmployeeIdAndCycleId(UUID employeeId, UUID cycleId);
}
