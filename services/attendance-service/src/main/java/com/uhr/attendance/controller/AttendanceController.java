package com.uhr.attendance.controller;

import com.uhr.attendance.entity.AttendanceRecord;
import com.uhr.attendance.entity.Shift;
import com.uhr.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<AttendanceRecord>> list() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<AttendanceRecord> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AttendanceRecord>> getByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }

    @GetMapping("/employee/{employeeId}/range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AttendanceRecord>> getByEmployeeAndRange(
            @PathVariable UUID employeeId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ResponseEntity.ok(service.findByEmployeeAndDateRange(employeeId, from, to));
    }

    @PostMapping("/check-in")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AttendanceRecord> checkIn(@RequestBody CheckInRequest req) {
        return ResponseEntity.ok(service.checkIn(req.employeeId(), req.method(), req.location(), req.ip()));
    }

    @PostMapping("/check-out")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AttendanceRecord> checkOut(@RequestBody CheckOutRequest req) {
        return ResponseEntity.ok(service.checkOut(req.employeeId(), req.method(), req.location(), req.ip()));
    }

    @PostMapping("/manual")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<AttendanceRecord> manualEntry(@RequestBody AttendanceRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.manualEntry(record));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<AttendanceRecord> update(@PathVariable UUID id, @RequestBody AttendanceRecord record) {
        return ResponseEntity.ok(service.update(id, record));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Shifts
    @GetMapping("/shifts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Shift>> listShifts() {
        return ResponseEntity.ok(service.findAllShifts());
    }

    @GetMapping("/shifts/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Shift> getShift(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findShiftById(id));
    }

    @PostMapping("/shifts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Shift> createShift(@RequestBody Shift shift) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createShift(shift));
    }

    @PutMapping("/shifts/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Shift> updateShift(@PathVariable UUID id, @RequestBody Shift shift) {
        return ResponseEntity.ok(service.updateShift(id, shift));
    }

    @DeleteMapping("/shifts/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deleteShift(@PathVariable UUID id) {
        service.deleteShift(id);
        return ResponseEntity.noContent().build();
    }
}
