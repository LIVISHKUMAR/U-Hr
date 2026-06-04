package com.uhr.analytics.controller;

import com.uhr.analytics.service.HRMetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics/metrics")
@RequiredArgsConstructor
public class HRMetricsController {

    private final HRMetricsService service;

    @GetMapping("/headcount")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> headcount() { return ResponseEntity.ok(service.getTotalHeadcount()); }

    @GetMapping("/turnover")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> turnover() { return ResponseEntity.ok(service.getTurnoverRate()); }

    @GetMapping("/cost-per-hire")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> costPerHire() { return ResponseEntity.ok(service.getCostPerHire()); }

    @GetMapping("/time-to-hire")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> timeToHire() { return ResponseEntity.ok(service.getTimeToHire()); }

    @GetMapping("/gender-pay-gap")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','PAYROLL_MANAGER')")
    public ResponseEntity<Map<String, Object>> genderPayGap() { return ResponseEntity.ok(service.getGenderPayGap()); }

    @GetMapping("/absenteeism")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> absenteeism() { return ResponseEntity.ok(service.getAbsenteeismRate()); }

    @GetMapping("/training-hours")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> trainingHours() { return ResponseEntity.ok(service.getTrainingHoursPerEmployee()); }

    @GetMapping("/performance-distribution")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> performanceDistribution() { return ResponseEntity.ok(service.getPerformanceDistribution()); }

    @GetMapping("/engagement-score")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> engagementScore() { return ResponseEntity.ok(service.getEngagementScore()); }

    @GetMapping("/succession-readiness")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> successionReadiness() { return ResponseEntity.ok(service.getSuccessionReadiness()); }

    @GetMapping("/skills-coverage")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> skillsCoverage() { return ResponseEntity.ok(service.getSkillsCoverage()); }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> all() { return ResponseEntity.ok(service.getAllMetrics()); }
}
