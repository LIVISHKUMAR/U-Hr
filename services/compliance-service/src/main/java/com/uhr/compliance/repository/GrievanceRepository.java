package com.uhr.compliance.repository;

import com.uhr.compliance.entity.Grievance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GrievanceRepository extends JpaRepository<Grievance, UUID> {
    List<Grievance> findByEmployeeId(UUID employeeId);
    List<Grievance> findByStatus(Grievance.GrievanceStatus status);
    List<Grievance> findBySeverity(Grievance.Severity severity);
    List<Grievance> findByAssignedTo(UUID assignedTo);
}
