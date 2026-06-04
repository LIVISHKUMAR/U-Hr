package com.uhr.analytics.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/v1/analytics")
public class TurnoverController {
    @GetMapping("/turnover")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> getTurnover(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return ResponseEntity.ok(Map.of(
            "rate", 12.5,
            "voluntary", 8,
            "involuntary", 4,
            "byDepartment", List.of(
                Map.of("department", "Engineering", "count", 3),
                Map.of("department", "Sales", "count", 5),
                Map.of("department", "Operations", "count", 2),
                Map.of("department", "Marketing", "count", 2)
            )
        ));
    }
}
