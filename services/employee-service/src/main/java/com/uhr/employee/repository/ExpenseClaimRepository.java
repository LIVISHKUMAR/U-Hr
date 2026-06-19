package com.uhr.employee.repository;

import com.uhr.employee.entity.ExpenseClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, UUID> {
    List<ExpenseClaim> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);
    List<ExpenseClaim> findByManagerIdAndStatusOrderByCreatedAtDesc(UUID managerId, String status);
    List<ExpenseClaim> findByCompanyIdAndStatusOrderByCreatedAtDesc(UUID companyId, String status);
    List<ExpenseClaim> findByStatusIn(List<String> statuses);
}
