package com.uhr.employee.repository;

import com.uhr.employee.entity.SuccessionReviewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SuccessionReviewHistoryRepository extends JpaRepository<SuccessionReviewHistory, UUID> {
  List<SuccessionReviewHistory> findByPlanIdOrderByCreatedAtDesc(UUID planId);
  List<SuccessionReviewHistory> findByCandidateIdOrderByCreatedAtDesc(UUID candidateId);
}
