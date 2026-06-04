package com.uhr.attendance.repository;

import com.uhr.attendance.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, UUID> {
    List<AttendanceRecord> findByEmployeeIdOrderByAttendanceDateDesc(UUID employeeId);
    List<AttendanceRecord> findByEmployeeIdAndAttendanceDateBetween(UUID employeeId, LocalDate from, LocalDate to);
    Optional<AttendanceRecord> findByEmployeeIdAndAttendanceDate(UUID employeeId, LocalDate date);
    List<AttendanceRecord> findByAttendanceDate(LocalDate date);
    List<AttendanceRecord> findByEmployeeIdAndStatus(UUID employeeId, String status);
}
