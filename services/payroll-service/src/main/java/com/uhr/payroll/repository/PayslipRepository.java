package com.uhr.payroll.repository;

import com.uhr.payroll.entity.Payslip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, UUID> {
    List<Payslip> findByCompanyIdAndMonthAndYear(UUID companyId, Integer month, Integer year);
    
    Optional<Payslip> findByEmployeeIdAndMonthAndYear(UUID employeeId, Integer month, Integer year);
    
    List<Payslip> findByEmployeeId(UUID employeeId);
    
    List<Payslip> findByPayrollRunId(UUID payrollRunId);
}
