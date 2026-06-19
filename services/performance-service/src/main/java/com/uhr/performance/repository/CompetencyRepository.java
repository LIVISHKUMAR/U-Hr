package com.uhr.performance.repository;

import com.uhr.performance.entity.Competency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CompetencyRepository extends JpaRepository<Competency, UUID> {
    List<Competency> findByCompanyIdAndIsActiveTrue(UUID companyId);
    List<Competency> findByCategoryAndIsActiveTrue(String category);
}
