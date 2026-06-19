package com.uhr.attendance.controller;

import com.uhr.attendance.dto.RegularizationRequest;
import com.uhr.attendance.entity.AttendanceRegularization;
import com.uhr.attendance.service.RegularizationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance/regularizations")
@RequiredArgsConstructor
public class RegularizationController {

    private final RegularizationService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN','MANAGER')")
    public ResponseEntity<List<AttendanceRegularization>> list(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(status == null
                ? service.findByStatus("PENDING")
                : service.findByStatus(status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AttendanceRegularization> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AttendanceRegularization>> byEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AttendanceRegularization> submit(@Valid @RequestBody RegularizationRequest req,
                                                           HttpServletRequest httpReq) {
        UUID requestedBy = currentUserId();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(req, requestedBy, httpReq));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','MANAGER','HR_ADMIN')")
    public ResponseEntity<AttendanceRegularization> approve(@PathVariable UUID id,
                                                           @RequestBody Map<String, Object> body,
                                                           HttpServletRequest httpReq) {
        UUID approverId = parseId(body.get("approverId"));
        String comment = body.getOrDefault("comment", "").toString();
        return ResponseEntity.ok(service.approve(id, approverId, comment, httpReq));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','MANAGER','HR_ADMIN')")
    public ResponseEntity<AttendanceRegularization> reject(@PathVariable UUID id,
                                                          @RequestBody Map<String, Object> body,
                                                          HttpServletRequest httpReq) {
        UUID approverId = parseId(body.get("approverId"));
        String reason = body.getOrDefault("reason", "").toString();
        return ResponseEntity.ok(service.reject(id, approverId, reason, httpReq));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AttendanceRegularization> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(service.cancel(id));
    }

    private UUID currentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        try {
            return auth == null || auth.getPrincipal() == null
                    ? new UUID(0L, 0L)
                    : UUID.fromString(auth.getName());
        } catch (Exception e) {
            return new UUID(0L, 0L);
        }
    }

    private UUID parseId(Object raw) {
        if (raw == null) return new UUID(0L, 0L);
        return UUID.fromString(raw.toString());
    }
}
