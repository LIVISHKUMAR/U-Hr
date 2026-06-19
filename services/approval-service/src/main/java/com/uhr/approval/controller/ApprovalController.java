package com.uhr.approval.controller;

import com.uhr.approval.dto.DecisionRequest;
import com.uhr.approval.dto.SubmitRequest;
import com.uhr.approval.entity.*;
import com.uhr.approval.service.ApprovalService;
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

    @PutMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalRequest> cancel(@PathVariable UUID id, @RequestBody(required = false) Map<String, Object> body) {
        String reason = body == null ? null : (String) body.getOrDefault("reason", "Cancelled by requester");
        return ResponseEntity.ok(service.cancel(id, reason));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN','MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<ApprovalRequest>> getPending() {
        return ResponseEntity.ok(service.getPending());
    }

    @GetMapping("/open")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalRequest>> getOpen() {
        return ResponseEntity.ok(service.getOpen());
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

    @GetMapping("/{id}/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WorkflowHistory>> getHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getHistory(id));
    }

    @GetMapping("/steps/{stepId}/actions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WorkflowStepAction>> getStepActions(@PathVariable UUID stepId) {
        return ResponseEntity.ok(service.getStepActions(stepId));
    }

    @PostMapping("/steps/{stepId}/comments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<WorkflowStepAction> addComment(@PathVariable UUID stepId,
                                                         @RequestBody Map<String, Object> body) {
        UUID actorId = body.get("actorId") == null ? null : UUID.fromString(body.get("actorId").toString());
        String actorName = body.getOrDefault("actorName", "user").toString();
        String comment = body.getOrDefault("comment", "").toString();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addComment(stepId, actorId, actorName, comment));
    }

    @PostMapping("/steps/{stepId}/delegate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalStep> delegateStep(@PathVariable UUID stepId,
                                                     @RequestBody Map<String, Object> body) {
        UUID fromUserId = body.get("fromUserId") == null ? null : UUID.fromString(body.get("fromUserId").toString());
        UUID toUserId = UUID.fromString(body.get("toUserId").toString());
        String reason = body.getOrDefault("reason", "").toString();
        return ResponseEntity.ok(service.delegateStep(stepId, fromUserId, toUserId, reason));
    }

    @PostMapping("/steps/{stepId}/escalate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<WorkflowEscalation> escalate(@PathVariable UUID stepId,
                                                       @RequestBody Map<String, Object> body) {
        String toRole = body.getOrDefault("toRole", "HR_MANAGER").toString();
        UUID toUser = body.get("toUser") == null ? null : UUID.fromString(body.get("toUser").toString());
        String reason = body.getOrDefault("reason", "SLA breach").toString();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.escalate(stepId, toRole, toUser, reason));
    }

    @GetMapping("/escalations/open")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<WorkflowEscalation>> openEscalations() {
        return ResponseEntity.ok(service.getOpenEscalations());
    }

    @PutMapping("/escalations/{id}/resolve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<WorkflowEscalation> resolveEscalation(@PathVariable UUID id,
                                                                @RequestBody Map<String, Object> body) {
        String resolution = body.getOrDefault("resolution", "Acknowledged").toString();
        return ResponseEntity.ok(service.resolveEscalation(id, resolution));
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
