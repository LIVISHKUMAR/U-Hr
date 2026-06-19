package com.uhr.employee.controller;

import com.uhr.employee.entity.SuccessionCandidate;
import com.uhr.employee.entity.SuccessionPlan;
import com.uhr.employee.entity.SuccessionReviewHistory;
import com.uhr.employee.service.SuccessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/succession")
@RequiredArgsConstructor
public class SuccessionController {

    private final SuccessionService service;

    // ========== Plans ==========

    @GetMapping("/plans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<SuccessionPlan>> listPlans(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.listPlans(companyId));
    }

    @GetMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<SuccessionPlan> getPlan(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getPlan(id));
    }

    @PostMapping("/plans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<SuccessionPlan> createPlan(@RequestBody SuccessionPlan plan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPlan(plan));
    }

    @PutMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<SuccessionPlan> updatePlan(@PathVariable UUID id, @RequestBody SuccessionPlan plan) {
        return ResponseEntity.ok(service.updatePlan(id, plan));
    }

    @DeleteMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deletePlan(@PathVariable UUID id) {
        service.deletePlan(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Candidates ==========

    @GetMapping("/plans/{planId}/candidates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<SuccessionCandidate>> listCandidates(@PathVariable UUID planId) {
        return ResponseEntity.ok(service.listCandidates(planId));
    }

    @PostMapping("/plans/{planId}/candidates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<SuccessionCandidate> addCandidate(
            @PathVariable UUID planId, @RequestBody SuccessionCandidate candidate) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addCandidate(planId, candidate));
    }

    @PutMapping("/candidates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<SuccessionCandidate> updateCandidate(
            @PathVariable UUID id, @RequestBody SuccessionCandidate candidate) {
        return ResponseEntity.ok(service.updateCandidate(id, candidate));
    }

    @DeleteMapping("/candidates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> removeCandidate(@PathVariable UUID id) {
        service.removeCandidate(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Reviews ==========

    @GetMapping("/plans/{planId}/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<SuccessionReviewHistory>> listReviews(@PathVariable UUID planId) {
        return ResponseEntity.ok(service.listReviews(planId));
    }

    @PostMapping("/plans/{planId}/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<SuccessionReviewHistory> addReview(
            @PathVariable UUID planId,
            @RequestParam UUID reviewedBy,
            @RequestParam String action,
            @RequestBody(required = false) String comments) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addReview(planId, reviewedBy, action, comments, null));
    }
}
