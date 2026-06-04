package com.uhr.benefits.controller;

import com.uhr.benefits.entity.*;
import com.uhr.benefits.service.BenefitsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/benefits")
@RequiredArgsConstructor
public class BenefitsController {

    private final BenefitsService benefitsService;

    // --- Plans ---

    @GetMapping("/plans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<BenefitPlan>> getAllPlans() {
        return ResponseEntity.ok(benefitsService.getAllPlans());
    }

    @GetMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<BenefitPlan> getPlanById(@PathVariable UUID id) {
        return ResponseEntity.ok(benefitsService.getPlanById(id));
    }

    @PostMapping("/plans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<BenefitPlan> createPlan(@Valid @RequestBody BenefitPlan plan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(benefitsService.createPlan(plan));
    }

    @PutMapping("/plans/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<BenefitPlan> updatePlan(@PathVariable UUID id, @Valid @RequestBody BenefitPlan plan) {
        return ResponseEntity.ok(benefitsService.updatePlan(id, plan));
    }

    @DeleteMapping("/plans/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deletePlan(@PathVariable UUID id) {
        benefitsService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/plans/company/{companyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<BenefitPlan>> getPlansByCompany(@PathVariable UUID companyId) {
        return ResponseEntity.ok(benefitsService.getPlansByCompany(companyId));
    }

    // --- Enrollments ---

    @GetMapping("/enrollments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<BenefitEnrollment>> getAllEnrollments() {
        return ResponseEntity.ok(benefitsService.getAllEnrollments());
    }

    @GetMapping("/enrollments/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<BenefitEnrollment> getEnrollmentById(@PathVariable UUID id) {
        return ResponseEntity.ok(benefitsService.getEnrollmentById(id));
    }

    @PostMapping("/enrollments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<BenefitEnrollment> createEnrollment(@Valid @RequestBody BenefitEnrollment enrollment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(benefitsService.createEnrollment(enrollment));
    }

    @PutMapping("/enrollments/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<BenefitEnrollment> updateEnrollmentStatus(
            @PathVariable UUID id,
            @RequestParam BenefitEnrollment.EnrollmentStatus status) {
        return ResponseEntity.ok(benefitsService.updateEnrollmentStatus(id, status));
    }

    @GetMapping("/enrollments/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<BenefitEnrollment>> getEnrollmentsByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(benefitsService.getEnrollmentsByEmployee(employeeId));
    }

    @GetMapping("/enrollments/plan/{planId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<BenefitEnrollment>> getEnrollmentsByPlan(@PathVariable UUID planId) {
        return ResponseEntity.ok(benefitsService.getEnrollmentsByPlan(planId));
    }

    // --- Claims ---

    @GetMapping("/claims")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<BenefitClaim>> getAllClaims() {
        return ResponseEntity.ok(benefitsService.getAllClaims());
    }

    @GetMapping("/claims/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<BenefitClaim> getClaimById(@PathVariable UUID id) {
        return ResponseEntity.ok(benefitsService.getClaimById(id));
    }

    @PostMapping("/claims")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity< BenefitClaim> createClaim(@Valid @RequestBody BenefitClaim claim) {
        return ResponseEntity.status(HttpStatus.CREATED).body(benefitsService.createClaim(claim));
    }

    @PutMapping("/claims/{id}/process")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<BenefitClaim> processClaim(
            @PathVariable UUID id,
            @RequestParam BenefitClaim.ClaimStatus status,
            @RequestParam UUID approvedBy) {
        return ResponseEntity.ok(benefitsService.processClaim(id, status, approvedBy));
    }

    @GetMapping("/claims/enrollment/{enrollmentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<BenefitClaim>> getClaimsByEnrollment(@PathVariable UUID enrollmentId) {
        return ResponseEntity.ok(benefitsService.getClaimsByEnrollment(enrollmentId));
    }
}
