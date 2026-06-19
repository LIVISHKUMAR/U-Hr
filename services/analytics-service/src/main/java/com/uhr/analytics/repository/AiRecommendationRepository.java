package com.uhr.analytics.repository;

import com.uhr.analytics.entity.AiRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface AiRecommendationRepository extends JpaRepository<AiRecommendation, UUID> {
  List<AiRecommendation> findByEmployeeIdAndStatusOrderByCreatedAtDesc(UUID employeeId, String status);
  List<AiRecommendation> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);
  List<AiRecommendation> findByCompanyIdAndStatus(UUID companyId, String status);
  long countByEmployeeIdAndStatus(UUID employeeId, String status);
}
