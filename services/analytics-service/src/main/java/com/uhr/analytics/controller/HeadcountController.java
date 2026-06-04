package com.uhr.analytics.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/v1/analytics")
public class HeadcountController {
    @GetMapping("/headcount")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> getHeadcount() {
        return ResponseEntity.ok(Map.of(
            "total", 150,
            "active", 142,
            "byDepartment", List.of(
                Map.of("department", "Engineering", "count", 45),
                Map.of("department", "HR", "count", 12),
                Map.of("department", "Finance", "count", 10),
                Map.of("department", "Marketing", "count", 15),
                Map.of("department", "Operations", "count", 25),
                Map.of("department", "Sales", "count", 35)
            ),
            "byEmploymentType", List.of(
                Map.of("type", "FULL_TIME", "count", 120),
                Map.of("type", "PART_TIME", "count", 10),
                Map.of("type", "CONTRACT", "count", 15),
                Map.of("type", "INTERN", "count", 5)
            )
        ));
    }
}
