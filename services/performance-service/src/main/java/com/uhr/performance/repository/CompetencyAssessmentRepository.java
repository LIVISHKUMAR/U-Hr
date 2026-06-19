package com.uhr.performance.repository;

import com.uhr.performance.entity.CompetencyAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CompetencyAssessmentRepository extends JpaRepository<CompetencyAssessment, UUID> {
    List<CompetencyAssessment> findByEmployeeId(UUID employeeId);
    List<CompetencyAssessment> findByEmployeeIdAndCycleId(UUID employeeId, UUID cycleId);
    List<CompetencyAssessment> findByCompetencyId(UUID competencyId);
}
