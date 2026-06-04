package com.uhr.performance.controller;

import com.uhr.performance.entity.Appraisal;
import com.uhr.performance.entity.AppraisalCycle;
import com.uhr.performance.entity.Goal;
import com.uhr.performance.service.PerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/performance")
@RequiredArgsConstructor
public class PerformanceController {

    private final PerformanceService performanceService;

    @PostMapping("/cycles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<AppraisalCycle> createCycle(@RequestBody AppraisalCycle cycle) {
        return ResponseEntity.status(HttpStatus.CREATED).body(performanceService.createCycle(cycle));
    }

    @PutMapping("/cycles/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<AppraisalCycle> updateCycle(@PathVariable UUID id, @RequestBody AppraisalCycle cycle) {
        return ResponseEntity.ok(performanceService.updateCycle(id, cycle));
    }

    @DeleteMapping("/cycles/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCycle(@PathVariable UUID id) {
        performanceService.deleteCycle(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cycles/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<AppraisalCycle> getCycle(@PathVariable UUID id) {
        return ResponseEntity.ok(performanceService.getCycle(id));
    }

    @GetMapping("/cycles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<List<AppraisalCycle>> getAllCycles() {
        return ResponseEntity.ok(performanceService.getAllCycles());
    }

    @PostMapping("/goals")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Goal> createGoal(@RequestBody Goal goal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(performanceService.createGoal(goal));
    }

    @PutMapping("/goals/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Goal> updateGoal(@PathVariable UUID id, @RequestBody Goal goal) {
        return ResponseEntity.ok(performanceService.updateGoal(id, goal));
    }

    @DeleteMapping("/goals/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteGoal(@PathVariable UUID id) {
        performanceService.deleteGoal(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/goals/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Goal> getGoal(@PathVariable UUID id) {
        return ResponseEntity.ok(performanceService.getGoal(id));
    }

    @GetMapping("/goals")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Goal>> getAllGoals() {
        return ResponseEntity.ok(performanceService.getAllGoals());
    }

    @PostMapping("/appraisals")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Appraisal> createAppraisal(@RequestBody Appraisal appraisal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(performanceService.createAppraisal(appraisal));
    }

    @PutMapping("/appraisals/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Appraisal> updateAppraisal(@PathVariable UUID id, @RequestBody Appraisal appraisal) {
        return ResponseEntity.ok(performanceService.updateAppraisal(id, appraisal));
    }

    @DeleteMapping("/appraisals/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteAppraisal(@PathVariable UUID id) {
        performanceService.deleteAppraisal(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/appraisals/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<Appraisal> getAppraisal(@PathVariable UUID id) {
        return ResponseEntity.ok(performanceService.getAppraisal(id));
    }

    @GetMapping("/appraisals")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<List<Appraisal>> getAllAppraisals() {
        return ResponseEntity.ok(performanceService.getAllAppraisals());
    }

    @PostMapping("/appraisals/{id}/calculate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Appraisal> calculateFinalRating(@PathVariable UUID id) {
        return ResponseEntity.ok(performanceService.calculateFinalRating(id));
    }
}