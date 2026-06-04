package com.uhr.analytics.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/v1/analytics")
public class DashboardController {
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(Map.of(
            "headcount", Map.of("total", 150, "active", 142, "newHiresThisMonth", 5),
            "attendanceRate", 94.3,
            "openPositions", 8,
            "pendingLeaves", 12
        ));
    }
}
