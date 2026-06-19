package com.uhr.approval.controller;

import com.uhr.approval.entity.*;
import com.uhr.approval.service.WorkflowTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/approvals/workflows")
@RequiredArgsConstructor
public class WorkflowTemplateController {

    private final WorkflowTemplateService service;

    // ============ Workflows ============
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalWorkflow>> list() { return ResponseEntity.ok(service.listWorkflows()); }

    @GetMapping("/active")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalWorkflow>> listActive() { return ResponseEntity.ok(service.listActiveWorkflows()); }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalWorkflow> get(@PathVariable UUID id) { return ResponseEntity.ok(service.getWorkflow(id)); }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ApprovalWorkflow> create(@RequestBody ApprovalWorkflow w) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createWorkflow(w));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ApprovalWorkflow> update(@PathVariable UUID id, @RequestBody ApprovalWorkflow w) {
        return ResponseEntity.ok(service.updateWorkflow(id, w));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteWorkflow(id);
        return ResponseEntity.noContent().build();
    }

    // ============ Step templates ============
    @GetMapping("/{workflowKey}/steps")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<WorkflowStepTemplate>> listSteps(@PathVariable String workflowKey) {
        return ResponseEntity.ok(service.listStepTemplates(workflowKey));
    }

    @PutMapping("/{workflowKey}/steps")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<List<WorkflowStepTemplate>> replaceSteps(@PathVariable String workflowKey,
                                                                   @RequestBody List<WorkflowStepTemplate> steps) {
        return ResponseEntity.ok(service.replaceStepTemplates(workflowKey, steps));
    }
}
