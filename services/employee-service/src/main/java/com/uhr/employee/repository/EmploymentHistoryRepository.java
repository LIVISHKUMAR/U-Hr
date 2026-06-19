package com.uhr.employee.repository;

import com.uhr.employee.entity.EmploymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmploymentHistoryRepository
        extends JpaRepository<EmploymentHistory, UUID> {
    List<EmploymentHistory> findAllByEmployeeIdOrderByEffectiveFromDesc(UUID employeeId);
    List<EmploymentHistory> findAllByChangeType(String changeType);
}
