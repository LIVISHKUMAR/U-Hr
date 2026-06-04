package com.uhr.leave.repository;
import com.uhr.leave.entity.LeaveApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, UUID> {
    List<LeaveApplication> findByEmployeeIdOrderByCreatedAtDesc(UUID empId);
    List<LeaveApplication> findByEmployeeIdAndStatus(UUID empId, String status);
    List<LeaveApplication> findByStatus(String status);
    List<LeaveApplication> findByApproverId(UUID approverId);
    List<LeaveApplication> findByEmployeeIdAndFromDateBetween(UUID empId, LocalDate from, LocalDate to);
}
