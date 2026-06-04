package com.uhr.approval.controller;

import com.uhr.approval.dto.DecisionRequest;
import com.uhr.approval.dto.SubmitRequest;
import com.uhr.approval.entity.ApprovalRequest;
import com.uhr.approval.entity.ApprovalStep;
import com.uhr.approval.entity.ApprovalWorkflow;
import com.uhr.approval.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService service;

    @PostMapping("/submit")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalRequest> submit(@RequestBody SubmitRequest req) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        UUID requesterId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String requesterName = auth != null ? auth.getName() : "system";
        String requesterRole = auth != null && !auth.getAuthorities().isEmpty()
                ? auth.getAuthorities().iterator().next().getAuthority() : "USER";
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(req, requesterId, requesterName, requesterRole));
    }

    @PostMapping("/{id}/decide")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalRequest> decide(@PathVariable UUID id, @RequestBody DecisionRequest decision) {
        return ResponseEntity.ok(service.decide(id, decision));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<ApprovalRequest>> getPending() {
        return ResponseEntity.ok(service.getPending());
    }

    @GetMapping("/requester/{requesterId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalRequest>> getByRequester(@PathVariable UUID requesterId) {
        return ResponseEntity.ok(service.getByRequester(requesterId));
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalRequest>> getByEntity(
            @PathVariable String entityType,
            @PathVariable UUID entityId) {
        return ResponseEntity.ok(service.getByEntity(entityType, entityId));
    }

    @GetMapping("/{id}/steps")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalStep>> getSteps(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getSteps(id));
    }

    @GetMapping("/approver/{approverId}/pending")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalStep>> getPendingForApprover(@PathVariable String approverId) {
        return ResponseEntity.ok(service.getPendingForApprover(approverId));
    }

    @PostMapping("/workflows")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN')")
    public ResponseEntity<ApprovalWorkflow> createWorkflow(@RequestBody ApprovalWorkflow workflow) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createWorkflow(workflow));
    }

    @GetMapping("/workflows")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalWorkflow>> getAllWorkflows() {
        return ResponseEntity.ok(service.getAllWorkflows());
    }

    @PostMapping("/workflows/seed")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN')")
    public ResponseEntity<String> seedDefaults() {
        service.seedDefaultWorkflows();
        return ResponseEntity.ok("Default workflows seeded");
    }
}
