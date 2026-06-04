package com.uhr.payroll.repository;
import com.uhr.payroll.entity.PayrollRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;
@Repository
public interface PayrollRunRepository extends JpaRepository<PayrollRun, UUID> {
  List<PayrollRun> findByCompanyIdAndMonthAndYear(UUID companyId, Integer month, Integer year);
  List<PayrollRun> findByEmployeeId(UUID employeeId);
  List<PayrollRun> findByEmployeeIdAndMonthAndYear(UUID employeeId, Integer month, Integer year);
  List<PayrollRun> findByStatus(String status);
}
