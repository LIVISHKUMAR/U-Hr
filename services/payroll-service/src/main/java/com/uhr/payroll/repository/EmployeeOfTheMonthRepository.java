package com.uhr.payroll.repository;

import com.uhr.payroll.entity.EmployeeOfTheMonth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeOfTheMonthRepository extends JpaRepository<EmployeeOfTheMonth, UUID> {
    Optional<EmployeeOfTheMonth> findByCompanyIdAndAwardMonthAndAwardYearAndStatus(
            UUID companyId, Integer month, Integer year, String status);

    List<EmployeeOfTheMonth> findByCompanyIdAndStatus(UUID companyId, String status);

    List<EmployeeOfTheMonth> findByEmployeeIdAndStatus(UUID employeeId, String status);

    @Query("SELECT e FROM EmployeeOfTheMonth e WHERE e.companyId = ?1 AND e.status = 'ACTIVE' " +
           "AND e.awardMonth = ?2 AND e.awardYear = ?3")
    Optional<EmployeeOfTheMonth> findActiveEotm(UUID companyId, Integer month, Integer year);

    @Query("SELECT e FROM EmployeeOfTheMonth e WHERE e.companyId = ?1 ORDER BY e.awardYear DESC, e.awardMonth DESC")
    List<EmployeeOfTheMonth> findEotmHistory(UUID companyId);

    @Query("SELECT e FROM EmployeeOfTheMonth e WHERE e.employeeId = ?1 AND e.status = 'ACTIVE' " +
           "AND e.awardMonth = ?2 AND e.awardYear = ?3")
    Optional<EmployeeOfTheMonth> findByEmployeeAndPeriod(UUID employeeId, Integer month, Integer year);

    boolean existsByCompanyIdAndAwardMonthAndAwardYearAndStatus(
            UUID companyId, Integer month, Integer year, String status);
}
