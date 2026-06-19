package com.uhr.employee.repository;

import com.uhr.employee.entity.SuccessionCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SuccessionCandidateRepository extends JpaRepository<SuccessionCandidate, UUID> {
  List<SuccessionCandidate> findByPlanIdAndIsActiveTrue(UUID planId);
  List<SuccessionCandidate> findByPlanId(UUID planId);
  List<SuccessionCandidate> findByEmployeeId(UUID employeeId);
}
