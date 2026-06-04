package com.uhr.compliance.controller;

import com.uhr.compliance.entity.*;
import com.uhr.compliance.service.ComplianceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService complianceService;

    // --- Compliance Items ---

    @GetMapping("/items")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<ComplianceItem>> getAllComplianceItems() {
        return ResponseEntity.ok(complianceService.getAllComplianceItems());
    }

    @GetMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<ComplianceItem> getComplianceItemById(@PathVariable UUID id) {
        return ResponseEntity.ok(complianceService.getComplianceItemById(id));
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ComplianceItem> createComplianceItem(@Valid @RequestBody ComplianceItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complianceService.createComplianceItem(item));
    }

    @PutMapping("/items/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ComplianceItem> updateComplianceItem(@PathVariable UUID id, @Valid @RequestBody ComplianceItem item) {
        return ResponseEntity.ok(complianceService.updateComplianceItem(id, item));
    }

    @PutMapping("/items/{id}/file")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ComplianceItem> markAsFiled(@PathVariable UUID id, @RequestParam LocalDate filingDate) {
        return ResponseEntity.ok(complianceService.markAsFiled(id, filingDate));
    }

    @DeleteMapping("/items/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteComplianceItem(@PathVariable UUID id) {
        complianceService.deleteComplianceItem(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/items/company/{companyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<ComplianceItem>> getComplianceItemsByCompany(@PathVariable UUID companyId) {
        return ResponseEntity.ok(complianceService.getComplianceItemsByCompany(companyId));
    }

    // --- Grievances ---

    @GetMapping("/grievances")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Grievance>> getAllGrievances() {
        return ResponseEntity.ok(complianceService.getAllGrievances());
    }

    @GetMapping("/grievances/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Grievance> getGrievanceById(@PathVariable UUID id) {
        return ResponseEntity.ok(complianceService.getGrievanceById(id));
    }

    @PostMapping("/grievances")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Grievance> createGrievance(@Valid @RequestBody Grievance grievance) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complianceService.createGrievance(grievance));
    }

    @PutMapping("/grievances/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Grievance> updateGrievanceStatus(
            @PathVariable UUID id,
            @RequestParam Grievance.GrievanceStatus status,
            @RequestParam(required = false) String resolution) {
        return ResponseEntity.ok(complianceService.updateGrievanceStatus(id, status, resolution));
    }

    @PutMapping("/grievances/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Grievance> assignGrievance(@PathVariable UUID id, @RequestParam UUID assignedTo) {
        return ResponseEntity.ok(complianceService.assignGrievance(id, assignedTo));
    }

    @GetMapping("/grievances/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Grievance>> getGrievancesByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(complianceService.getGrievancesByEmployee(employeeId));
    }

    // --- Policies ---

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Policy>> getAllPolicies() {
        return ResponseEntity.ok(complianceService.getAllPolicies());
    }

    @GetMapping("/policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Policy> getPolicyById(@PathVariable UUID id) {
        return ResponseEntity.ok(complianceService.getPolicyById(id));
    }

    @PostMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Policy> createPolicy(@Valid @RequestBody Policy policy) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complianceService.createPolicy(policy));
    }

    @PutMapping("/policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Policy> updatePolicy(@PathVariable UUID id, @Valid @RequestBody Policy policy) {
        return ResponseEntity.ok(complianceService.updatePolicy(id, policy));
    }

    @DeleteMapping("/policies/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deletePolicy(@PathVariable UUID id) {
        complianceService.deletePolicy(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/policies/company/{companyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Policy>> getPoliciesByCompany(@PathVariable UUID companyId) {
        return ResponseEntity.ok(complianceService.getPoliciesByCompany(companyId));
    }
}
