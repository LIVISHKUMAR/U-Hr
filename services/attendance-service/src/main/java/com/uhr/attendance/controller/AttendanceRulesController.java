package com.uhr.attendance.controller;

import com.uhr.attendance.entity.*;
import com.uhr.attendance.service.AttendanceRulesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/rules")
@RequiredArgsConstructor
public class AttendanceRulesController {

    private final AttendanceRulesService service;

    // ============ Shifts ============
    @GetMapping("/shifts")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Shift>> listShifts() { return ResponseEntity.ok(service.listShifts()); }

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

    // ============ Shift assignments ============
    @GetMapping("/shift-assignments/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ShiftAssignment>> listAssignments(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.listAssignmentsForEmployee(employeeId));
    }

    @PostMapping("/shift-assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<ShiftAssignment> assignShift(@RequestBody ShiftAssignment assignment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.assignShift(assignment));
    }

    @DeleteMapping("/shift-assignments/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> revokeAssignment(@PathVariable UUID id) {
        service.revokeAssignment(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Overtime rules ============
    @GetMapping("/overtime")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OvertimeRule>> listOvertime() { return ResponseEntity.ok(service.listOvertimeRules()); }

    @PostMapping("/overtime")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OvertimeRule> createOvertime(@RequestBody OvertimeRule rule) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOvertimeRule(rule));
    }

    @PutMapping("/overtime/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OvertimeRule> updateOvertime(@PathVariable UUID id, @RequestBody OvertimeRule rule) {
        return ResponseEntity.ok(service.updateOvertimeRule(id, rule));
    }

    @DeleteMapping("/overtime/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deleteOvertime(@PathVariable UUID id) {
        service.deleteOvertimeRule(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Late policies ============
    @GetMapping("/late-policies")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LatePolicy>> listLatePolicies() { return ResponseEntity.ok(service.listLatePolicies()); }

    @PostMapping("/late-policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<LatePolicy> createLatePolicy(@RequestBody LatePolicy policy) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createLatePolicy(policy));
    }

    @PutMapping("/late-policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<LatePolicy> updateLatePolicy(@PathVariable UUID id, @RequestBody LatePolicy policy) {
        return ResponseEntity.ok(service.updateLatePolicy(id, policy));
    }

    @DeleteMapping("/late-policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deleteLatePolicy(@PathVariable UUID id) {
        service.deleteLatePolicy(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Helper: preview-late ============
    @PostMapping("/preview-late")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> previewLate(@RequestBody Map<String, Object> body) {
        UUID companyId = body.get("companyId") != null ? UUID.fromString((String) body.get("companyId")) : null;
        java.time.LocalTime shiftStart = java.time.LocalTime.parse((String) body.get("shiftStart"));
        java.time.LocalTime checkIn   = java.time.LocalTime.parse((String) body.get("checkIn"));
        int late = service.computeLateMinutes(companyId, shiftStart, checkIn);
        return ResponseEntity.ok(Map.of("lateMinutes", late));
    }
}
