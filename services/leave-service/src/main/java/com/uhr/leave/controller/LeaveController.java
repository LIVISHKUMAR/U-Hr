package com.uhr.leave.controller;
import com.uhr.leave.entity.LeaveApplication;
import com.uhr.leave.entity.LeaveBalance;
import com.uhr.leave.entity.LeaveType;
import com.uhr.leave.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;
@RestController
@RequestMapping("/api/v1/leave")
@RequiredArgsConstructor
public class LeaveController {
    private final LeaveService service;

    @GetMapping("/types")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeaveType>> listTypes() { return ResponseEntity.ok(service.findAllLeaveTypes()); }
    @GetMapping("/types/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveType> getType(@PathVariable UUID id) { return ResponseEntity.ok(service.findLeaveTypeById(id)); }
    @PostMapping("/types")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<LeaveType> createType(@RequestBody LeaveType type) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createLeaveType(type)); }
    @PutMapping("/types/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<LeaveType> updateType(@PathVariable UUID id, @RequestBody LeaveType type) { return ResponseEntity.ok(service.updateLeaveType(id, type)); }

    @GetMapping("/balances")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeaveBalance>> getBalances(@RequestParam UUID employeeId, @RequestParam(required = false) Integer year) {
        if (year != null) {
            return ResponseEntity.ok(service.getBalance(employeeId).stream().filter(b -> year.equals(b.getYear())).toList());
        }
        return ResponseEntity.ok(service.getBalance(employeeId));
    }

    @GetMapping("/applications")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<LeaveApplication>> getApplications(@RequestParam UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }
    @PostMapping("/applications")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveApplication> apply(@RequestBody LeaveApplication app) { return ResponseEntity.status(HttpStatus.CREATED).body(service.apply(app)); }
    @PutMapping("/applications/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<LeaveApplication> approve(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        UUID approverId = UUID.fromString(body.get("approverId").toString());
        String comment = body.getOrDefault("comment", "").toString();
        return ResponseEntity.ok(service.approve(id, approverId, comment));
    }
    @PutMapping("/applications/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<LeaveApplication> reject(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        UUID approverId = UUID.fromString(body.get("approverId").toString());
        String reason = body.getOrDefault("reason", "").toString();
        return ResponseEntity.ok(service.reject(id, approverId, reason));
    }
    @PutMapping("/applications/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveApplication> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(service.cancel(id));
    }
}
