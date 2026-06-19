package com.uhr.attendance.service;

import com.uhr.attendance.entity.AttendanceRecord;
import com.uhr.attendance.entity.Shift;
import com.uhr.attendance.repository.AttendanceRecordRepository;
import com.uhr.attendance.repository.ShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRecordRepository repo;
    private final ShiftRepository shiftRepo;
    private final RegularizationService regularizationService;
    private final AttendanceRulesService attendanceRulesService;

    public List<AttendanceRecord> findAll() {
        return repo.findAll();
    }

    public AttendanceRecord findById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Attendance record not found"));
    }

    public List<AttendanceRecord> findByEmployee(UUID employeeId) {
        return repo.findByEmployeeIdOrderByAttendanceDateDesc(employeeId);
    }

    public List<AttendanceRecord> findByEmployeeAndDateRange(UUID employeeId, LocalDate from, LocalDate to) {
        return repo.findByEmployeeIdAndAttendanceDateBetween(employeeId, from, to);
    }

    public List<AttendanceRecord> findByTeam(List<UUID> employeeIds, LocalDate from, LocalDate to) {
        if (employeeIds == null || employeeIds.isEmpty()) return List.of();
        return repo.findByEmployeeIdAndAttendanceDateBetween(null, from, to).stream()
                .filter(r -> employeeIds.contains(r.getEmployeeId()))
                .toList();
    }

  @Transactional
  public AttendanceRecord checkIn(UUID employeeId, String method, String location, String ip) {
      LocalDate today = LocalDate.now();
      AttendanceRecord record = repo.findByEmployeeIdAndAttendanceDate(employeeId, today).orElse(new AttendanceRecord());
      if (record.getId() != null && record.getCheckInTime() != null) {
          throw new RuntimeException("Already checked in today");
      }
      record.setEmployeeId(employeeId);
      record.setAttendanceDate(today);
      record.setCheckInTime(LocalTime.now());
      record.setCheckInMethod(method);
      record.setCheckInLocation(location);
      record.setCheckInIp(ip);
      record.setStatus("PRESENT");
      AttendanceRecord saved = repo.save(record);
      regularizationService.applyLateCheck(saved);

      // Compute late minutes using AttendanceRulesService (LatePolicy grace period)
      if (saved.getShiftId() != null) {
          shiftRepo.findById(saved.getShiftId()).ifPresent(shift -> {
              int lateMinutes = attendanceRulesService.computeLateMinutes(null, shift.getStartTime(), saved.getCheckInTime());
              if (lateMinutes > 0) {
                  saved.setIsLate(true);
                  saved.setLateMinutes(lateMinutes);
              }
          });
      }
      return repo.save(saved);
  }

    @Transactional
    public AttendanceRecord checkOut(UUID employeeId, String method, String location, String ip) {
        LocalDate today = LocalDate.now();
        AttendanceRecord record = repo.findByEmployeeIdAndAttendanceDate(employeeId, today)
                .orElseThrow(() -> new RuntimeException("No check-in found for today"));
        if (record.getCheckOutTime() != null) {
            throw new RuntimeException("Already checked out today");
        }
        record.setCheckOutTime(LocalTime.now());
        record.setCheckOutMethod(method);
        record.setCheckOutLocation(location);
        record.setCheckOutIp(ip);
        if (record.getCheckInTime() != null) {
            Duration d = Duration.between(record.getCheckInTime(), record.getCheckOutTime());
            record.setWorkingHours(d.toMinutes() / 60.0);
        }
        regularizationService.applyLateCheck(record);
        return repo.save(record);
    }

    @Transactional
    public AttendanceRecord manualEntry(AttendanceRecord record) {
        AttendanceRecord saved = repo.save(record);
        regularizationService.applyLateCheck(saved);
        return repo.save(saved);
    }

    @Transactional
    public AttendanceRecord update(UUID id, AttendanceRecord update) {
        AttendanceRecord existing = findById(id);
        existing.setCheckInTime(update.getCheckInTime());
        existing.setCheckOutTime(update.getCheckOutTime());
        existing.setStatus(update.getStatus());
        existing.setWorkingHours(update.getWorkingHours());
        existing.setOvertimeHours(update.getOvertimeHours());
        existing.setNotes(update.getNotes());
        regularizationService.applyLateCheck(existing);
        return repo.save(existing);
    }

    @Transactional
    public void delete(UUID id) {
        repo.deleteById(id);
    }

    // Shift management
    public List<Shift> findAllShifts() {
        return shiftRepo.findAll();
    }

    public Shift findShiftById(UUID id) {
        return shiftRepo.findById(id).orElseThrow(() -> new RuntimeException("Shift not found"));
    }

    @Transactional
    public Shift createShift(Shift shift) {
        return shiftRepo.save(shift);
    }

    @Transactional
    public Shift updateShift(UUID id, Shift shift) {
        Shift existing = findShiftById(id);
        existing.setName(shift.getName());
        existing.setStartTime(shift.getStartTime());
        existing.setEndTime(shift.getEndTime());
        existing.setGracePeriodMinutes(shift.getGracePeriodMinutes());
        existing.setBreakDurationMinutes(shift.getBreakDurationMinutes());
        existing.setMinimumWorkingHours(shift.getMinimumWorkingHours());
        existing.setHalfDayThreshold(shift.getHalfDayThreshold());
        existing.setOvertimeRule(shift.getOvertimeRule());
        return shiftRepo.save(existing);
    }

    @Transactional
    public void deleteShift(UUID id) {
        shiftRepo.deleteById(id);
    }

    public Map<String, Object> getSummaryForEmployee(UUID employeeId, LocalDate from, LocalDate to) {
        var records = findByEmployeeAndDateRange(employeeId, from, to);
        long present = records.stream().filter(r -> "PRESENT".equals(r.getStatus())).count();
        long absent = records.stream().filter(r -> "ABSENT".equals(r.getStatus())).count();
        long late = records.stream().filter(r -> Boolean.TRUE.equals(r.getIsLate())).count();
        double totalHours = records.stream().filter(Objects::nonNull)
                .mapToDouble(r -> r.getWorkingHours() == null ? 0.0 : r.getWorkingHours()).sum();
        double totalOvertime = records.stream().mapToDouble(r -> r.getOvertimeHours() == null ? 0.0 : r.getOvertimeHours()).sum();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("employeeId", employeeId);
        summary.put("from", from);
        summary.put("to", to);
        summary.put("total", records.size());
        summary.put("present", present);
        summary.put("absent", absent);
        summary.put("late", late);
        summary.put("totalHours", totalHours);
        summary.put("totalOvertimeHours", totalOvertime);
        return summary;
    }

    public Map<String, Object> getTeamSummary(List<UUID> employeeIds, LocalDate from, LocalDate to) {
        var records = findByTeam(employeeIds, from, to);
        long present = records.stream().filter(r -> "PRESENT".equals(r.getStatus())).count();
        long late = records.stream().filter(r -> Boolean.TRUE.equals(r.getIsLate())).count();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("employeeCount", employeeIds == null ? 0 : employeeIds.size());
        summary.put("from", from);
        summary.put("to", to);
        summary.put("records", records.size());
        summary.put("present", present);
        summary.put("late", late);
        return summary;
    }
}
