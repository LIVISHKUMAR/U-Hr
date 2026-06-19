package com.uhr.employee.controller;

import com.uhr.employee.service.OrgChartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Phase 1.3 follow-up: org-chart endpoints.
 *
 * GET /api/v1/org-chart                    - full tree, roots first
 * GET /api/v1/org-chart/{managerId}        - subtree starting at a manager
 * GET /api/v1/org-chart/{managerId}/depth  - bounded subtree (avoid huge trees)
 */
@RestController
@RequestMapping("/api/v1/org-chart")
@RequiredArgsConstructor
public class OrgChartController {

    private final OrgChartService service;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OrgChartService.OrgNode>> full() {
        return ResponseEntity.ok(service.buildChart());
    }

    @GetMapping("/{managerId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrgChartService.OrgNode> subtree(@PathVariable UUID managerId) {
        return ResponseEntity.ok(service.subtreeFor(managerId, 10));
    }

    @GetMapping("/{managerId}/depth")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OrgChartService.OrgNode> subtreeBounded(
            @PathVariable UUID managerId,
            @RequestParam(defaultValue = "3") int maxDepth) {
        return ResponseEntity.ok(service.subtreeFor(managerId, Math.max(0, Math.min(maxDepth, 10))));
    }
}
