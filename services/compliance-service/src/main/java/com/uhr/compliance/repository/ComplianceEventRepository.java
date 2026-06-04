package com.uhr.compliance.repository;

import com.uhr.compliance.entity.ComplianceEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface ComplianceEventRepository extends JpaRepository<ComplianceEvent, UUID> {
    List<ComplianceEvent> findByStatus(String status);
    List<ComplianceEvent> findByCategory(String category);
    List<ComplianceEvent> findByDueDateBetween(LocalDate from, LocalDate to);
    List<ComplianceEvent> findByAssignedTo(String assignedTo);
}
