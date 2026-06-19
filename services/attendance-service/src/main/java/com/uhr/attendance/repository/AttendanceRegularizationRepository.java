package com.uhr.attendance.repository;

import com.uhr.attendance.entity.AttendanceRegularization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AttendanceRegularizationRepository extends JpaRepository<AttendanceRegularization, UUID> {
    List<AttendanceRegularization> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);
    List<AttendanceRegularization> findByStatus(String status);
    List<AttendanceRegularization> findByEmployeeIdAndAttendanceDate(UUID employeeId, LocalDate date);
}
