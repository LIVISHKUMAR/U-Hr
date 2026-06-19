package com.uhr.separation.controller;

import com.uhr.separation.entity.ClearanceItem;
import com.uhr.separation.entity.ExitInterview;
import com.uhr.separation.entity.FinalSettlement;
import com.uhr.separation.entity.Separation;
import com.uhr.separation.service.SeparationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/separation")
@RequiredArgsConstructor
public class SeparationController {

    private final SeparationService service;

    // --- Separation Records ---

    @GetMapping("/requests")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Separation>> getAll(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.findAll(companyId));
    }

    @GetMapping("/requests/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Separation> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping("/requests")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Separation> create(@RequestBody Separation separation) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(separation));
    }

    @PutMapping("/requests/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Separation> update(@PathVariable UUID id, @RequestBody Separation separation) {
        return ResponseEntity.ok(service.update(id, separation));
    }

    @PutMapping("/requests/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Separation> updateStatus(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.updateStatus(id, body.get("status")));
    }

    @DeleteMapping("/requests/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> getStats(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.getStats(companyId));
    }

    // --- Clearance ---

    @GetMapping("/clearance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<ClearanceItem>> getClearance(@RequestParam UUID separationId) {
        return ResponseEntity.ok(service.getClearanceItems(separationId));
    }

    @PostMapping("/clearance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ClearanceItem> addClearanceItem(@RequestBody ClearanceItem item) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addClearanceItem(item));
    }

    @PutMapping("/clearance/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ClearanceItem> updateClearanceItem(@PathVariable UUID itemId, @RequestBody ClearanceItem item) {
        return ResponseEntity.ok(service.updateClearanceItem(itemId, item));
    }

    @PutMapping("/clearance/{itemId}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ClearanceItem> completeClearance(@PathVariable UUID itemId, @RequestBody Map<String, UUID> body) {
        return ResponseEntity.ok(service.markClearanceCompleted(itemId, body.get("userId")));
    }

    @DeleteMapping("/clearance/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> deleteClearanceItem(@PathVariable UUID itemId) {
        service.deleteClearanceItem(itemId);
        return ResponseEntity.noContent().build();
    }

    // --- Exit Interviews ---

    @GetMapping("/exit-interviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<ExitInterview>> getExitInterviews(@RequestParam UUID separationId) {
        return ResponseEntity.ok(service.getExitInterviews(separationId));
    }

    @PostMapping("/exit-interviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ExitInterview> conductExitInterview(@RequestBody ExitInterview interview) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.conductExitInterview(interview));
    }

    // --- Final Settlement ---

    @GetMapping("/fnf/{separationId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<FinalSettlement>> getFnF(@PathVariable UUID separationId) {
        return ResponseEntity.ok(service.getFnFBySeparation(separationId));
    }

    @PostMapping("/fnf/{separationId}/calculate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<FinalSettlement> calculateFnF(@PathVariable UUID separationId) {
        return ResponseEntity.ok(service.calculateFnF(separationId));
    }

    @PutMapping("/fnf/{fnfId}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<FinalSettlement> approveFnF(@PathVariable UUID fnfId) {
        return ResponseEntity.ok(service.approveFnF(fnfId));
    }

    @PutMapping("/fnf/{fnfId}/pay")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<FinalSettlement> markFnFPaid(@PathVariable UUID fnfId) {
        return ResponseEntity.ok(service.markFnFPaid(fnfId));
    }
}
