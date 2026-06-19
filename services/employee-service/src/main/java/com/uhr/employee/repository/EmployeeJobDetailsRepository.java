package com.uhr.employee.repository;

import com.uhr.employee.entity.EmployeeJobDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeJobDetailsRepository
        extends JpaRepository<EmployeeJobDetails, UUID> {
    Optional<EmployeeJobDetails> findByEmployeeId(UUID employeeId);
    List<EmployeeJobDetails> findAllByDepartmentId(UUID departmentId);
    List<EmployeeJobDetails> findAllByReportingManagerId(UUID managerId);
    long countByDepartmentIdAndEmploymentStatus(UUID departmentId, String employmentStatus);
}
