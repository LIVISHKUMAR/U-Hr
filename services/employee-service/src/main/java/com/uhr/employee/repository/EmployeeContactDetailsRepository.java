package com.uhr.employee.repository;

import com.uhr.employee.entity.EmployeeContactDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeContactDetailsRepository
        extends JpaRepository<EmployeeContactDetails, UUID> {
    Optional<EmployeeContactDetails> findByEmployeeId(UUID employeeId);
    List<EmployeeContactDetails> findAllByPersonalEmailIgnoreCase(String personalEmail);
    List<EmployeeContactDetails> findAllByMobile(String mobile);
}
