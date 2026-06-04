package com.uhr.leave.repository;
import com.uhr.leave.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, UUID> {
    Optional<LeaveBalance> findByEmployeeIdAndLeaveTypeIdAndYear(UUID empId, UUID leaveTypeId, Integer year);
    List<LeaveBalance> findByEmployeeId(UUID employeeId);
    List<LeaveBalance> findByEmployeeIdAndYear(UUID employeeId, Integer year);
}
