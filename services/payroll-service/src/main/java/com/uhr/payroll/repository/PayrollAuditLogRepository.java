package com.uhr.payroll.repository;

import com.uhr.payroll.entity.PayrollAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PayrollAuditLogRepository extends JpaRepository<PayrollAuditLog, UUID> {
    List<PayrollAuditLog> findByPayrollRunId(UUID payrollRunId);
    
    List<PayrollAuditLog> findByEmployeeIdAndMonthAndYear(UUID employeeId, Integer month, Integer year);
    
    List<PayrollAuditLog> findByCompanyIdAndMonthAndYear(UUID companyId, Integer month, Integer year);
    
    List<PayrollAuditLog> findByCompanyIdAndEmployeeId(UUID companyId, UUID employeeId);
}
