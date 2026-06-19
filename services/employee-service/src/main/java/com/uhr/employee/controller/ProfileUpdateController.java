package com.uhr.employee.controller;

import com.uhr.employee.entity.ProfileUpdateRequest;
import com.uhr.employee.service.ProfileUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile-updates")
@RequiredArgsConstructor
public class ProfileUpdateController {

    private final ProfileUpdateService service;

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ProfileUpdateRequest>> listForEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.listForEmployee(employeeId));
    }

    @GetMapping("/approver/{approverId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ProfileUpdateRequest>> listForApprover(@PathVariable UUID approverId,
                                                                      @RequestParam(required = false) String status) {
        return ResponseEntity.ok(service.listForApprover(approverId, status));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MANAGER')")
    public ResponseEntity<List<ProfileUpdateRequest>> listPending() {
        return ResponseEntity.ok(service.listAllPending());
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileUpdateRequest> submit(@RequestBody ProfileUpdateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(req));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MANAGER')")
    public ResponseEntity<ProfileUpdateRequest> approve(@PathVariable UUID id,
                                                        @RequestBody(required = false) Map<String, Object> body,
                                                        @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String comments = body == null ? null : (String) body.get("comments");
        return ResponseEntity.ok(service.approve(id, parseUuid(userId), comments));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','MANAGER')")
    public ResponseEntity<ProfileUpdateRequest> reject(@PathVariable UUID id,
                                                       @RequestBody(required = false) Map<String, Object> body,
                                                       @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String comments = body == null ? null : (String) body.get("comments");
        return ResponseEntity.ok(service.reject(id, parseUuid(userId), comments));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProfileUpdateRequest> cancel(@PathVariable UUID id,
                                                       @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ResponseEntity.ok(service.cancel(id, parseUuid(userId)));
    }

    private UUID parseUuid(String s) {
        if (s == null || s.isBlank()) return null;
        try { return UUID.fromString(s); } catch (Exception e) { return null; }
    }
}
