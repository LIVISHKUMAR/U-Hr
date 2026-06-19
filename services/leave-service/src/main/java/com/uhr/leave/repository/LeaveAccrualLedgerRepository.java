package com.uhr.leave.repository;

import com.uhr.leave.entity.LeaveAccrualLedger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LeaveAccrualLedgerRepository extends JpaRepository<LeaveAccrualLedger, UUID> {
    List<LeaveAccrualLedger> findByEmployeeIdAndLeaveTypeIdOrderByCreatedAtDesc(
        UUID employeeId, UUID leaveTypeId);

    List<LeaveAccrualLedger> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);

    @Query("""
        SELECT COALESCE(SUM(l.days), 0) FROM LeaveAccrualLedger l
        WHERE l.employeeId = :employeeId
          AND l.leaveTypeId = :leaveTypeId
          AND l.periodYear = :year
          AND l.accrualType <> 'CANCEL'
        """)
    java.math.BigDecimal sumAccruedForYear(@Param("employeeId") UUID employeeId,
                                           @Param("leaveTypeId") UUID leaveTypeId,
                                           @Param("year") Integer year);
}
