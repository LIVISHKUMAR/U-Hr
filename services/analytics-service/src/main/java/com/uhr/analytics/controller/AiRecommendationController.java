package com.uhr.analytics.controller;

import com.uhr.analytics.entity.AiRecommendation;
import com.uhr.analytics.entity.AiRecommendationRule;
import com.uhr.analytics.service.AiRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai/recommendations")
@RequiredArgsConstructor
public class AiRecommendationController {

    private final AiRecommendationService service;

    // ========== Rules ==========

    @GetMapping("/rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<AiRecommendationRule>> listRules(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.listRules(companyId));
    }

    @GetMapping("/rules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<AiRecommendationRule> getRule(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getRule(id));
    }

    @PostMapping("/rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<AiRecommendationRule> createRule(@RequestBody AiRecommendationRule rule) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRule(rule));
    }

    @PutMapping("/rules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<AiRecommendationRule> updateRule(
            @PathVariable UUID id, @RequestBody AiRecommendationRule rule) {
        return ResponseEntity.ok(service.updateRule(id, rule));
    }

    @DeleteMapping("/rules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID id) {
        service.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    // ========== Evaluate ==========

    @PostMapping("/evaluate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<AiRecommendation>> evaluateRules(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.evaluateRules(companyId));
    }

    // ========== Recommendations ==========

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','EMPLOYEE')")
    public ResponseEntity<List<AiRecommendation>> getRecommendations(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.getRecommendations(employeeId));
    }

    @GetMapping("/employee/{employeeId}/status/{status}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','EMPLOYEE')")
    public ResponseEntity<List<AiRecommendation>> getRecommendationsByStatus(
            @PathVariable UUID employeeId, @PathVariable String status) {
        return ResponseEntity.ok(service.getRecommendationsByStatus(employeeId, status));
    }

    @PostMapping("/{id}/dismiss")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','EMPLOYEE')")
    public ResponseEntity<AiRecommendation> dismissRecommendation(@PathVariable UUID id) {
        return ResponseEntity.ok(service.dismissRecommendation(id));
    }

    @PostMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','EMPLOYEE')")
    public ResponseEntity<AiRecommendation> acknowledgeRecommendation(@PathVariable UUID id) {
        return ResponseEntity.ok(service.acknowledgeRecommendation(id));
    }
}
