package com.uhr.attendance.controller;

import com.uhr.attendance.entity.AttendanceRecord;
import com.uhr.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Reporting endpoints for attendance (employee + manager scope).
 */
@RestController
@RequestMapping("/api/v1/attendance/reports")
@RequiredArgsConstructor
public class AttendanceReportController {

    private final AttendanceService service;

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> employeeSummary(
            @PathVariable UUID employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.getSummaryForEmployee(employeeId, from, to));
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','MANAGER','HR_ADMIN')")
    public ResponseEntity<Map<String, Object>> teamSummary(
            @RequestParam List<UUID> employeeIds,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.getTeamSummary(employeeIds, from, to));
    }

    @GetMapping("/late")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<List<AttendanceRecord>> lateInstances(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.findAll().stream()
                .filter(r -> !r.getAttendanceDate().isBefore(from) && !r.getAttendanceDate().isAfter(to))
                .filter(r -> Boolean.TRUE.equals(r.getIsLate()))
                .toList());
    }
}
