package com.uhr.employee.repository;

import com.uhr.employee.entity.SuccessionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SuccessionPlanRepository extends JpaRepository<SuccessionPlan, UUID> {
  List<SuccessionPlan> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<SuccessionPlan> findByCompanyId(UUID companyId);
  List<SuccessionPlan> findByDepartmentId(UUID departmentId);
}
