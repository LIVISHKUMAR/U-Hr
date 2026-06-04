package com.uhr.payroll.repository;
import com.uhr.payroll.entity.SalaryStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, UUID> {
  Optional<SalaryStructure> findByEmployeeIdAndIsActiveTrue(UUID employeeId);
  List<SalaryStructure> findByCompanyId(UUID companyId);
  List<SalaryStructure> findByIsActiveTrue();
}
