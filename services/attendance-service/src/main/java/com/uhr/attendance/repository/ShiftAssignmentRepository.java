package com.uhr.attendance.repository;

import com.uhr.attendance.entity.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, UUID> {

    List<ShiftAssignment> findByEmployeeIdOrderByEffectiveFromDesc(UUID employeeId);

    @Query("SELECT sa FROM ShiftAssignment sa " +
           "WHERE sa.employeeId = :employeeId " +
           "  AND sa.effectiveFrom <= :date " +
           "  AND (sa.effectiveTo IS NULL OR sa.effectiveTo >= :date) " +
           "ORDER BY sa.effectiveFrom DESC")
    List<ShiftAssignment> findActiveForEmployeeOnDate(@Param("employeeId") UUID employeeId,
                                                     @Param("date") LocalDate date);

    default Optional<ShiftAssignment> findCurrentForEmployee(UUID employeeId, LocalDate date) {
        List<ShiftAssignment> list = findActiveForEmployeeOnDate(employeeId, date);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
