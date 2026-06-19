package com.uhr.employee.controller;

import com.uhr.employee.service.ManagerDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/manager")
@RequiredArgsConstructor
public class ManagerDashboardController {

    private final ManagerDashboardService service;

    @GetMapping("/team-summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> teamSummary(@RequestParam UUID managerId) {
        return ResponseEntity.ok(service.getTeamSummary(managerId));
    }

    @GetMapping("/team/{managerId}/direct-reports")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> directReports(@PathVariable UUID managerId) {
        return ResponseEntity.ok(service.getDirectReportIds(managerId));
    }
}
