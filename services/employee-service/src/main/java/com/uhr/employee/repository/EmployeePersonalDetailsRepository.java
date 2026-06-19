package com.uhr.employee.repository;

import com.uhr.employee.entity.EmployeePersonalDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeePersonalDetailsRepository
        extends JpaRepository<EmployeePersonalDetails, UUID> {
    Optional<EmployeePersonalDetails> findByEmployeeId(UUID employeeId);
    List<EmployeePersonalDetails> findByGovernmentId(String governmentId);
}
