package com.uhr.employee.controller;

import com.uhr.employee.entity.DataRetentionLog;
import com.uhr.employee.entity.DataRetentionPolicy;
import com.uhr.employee.service.DataRetentionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/retention")
@RequiredArgsConstructor
public class DataRetentionController {

    private final DataRetentionService service;

    // ========== Policies ==========

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','DATA_ADMIN')")
    public ResponseEntity<List<DataRetentionPolicy>> listPolicies(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.listPolicies(companyId));
    }

    @GetMapping("/policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','DATA_ADMIN')")
    public ResponseEntity<DataRetentionPolicy> getPolicy(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getPolicy(id));
    }

    @PostMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','DATA_ADMIN')")
    public ResponseEntity<DataRetentionPolicy> createPolicy(@RequestBody DataRetentionPolicy policy) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPolicy(policy));
    }

    @PutMapping("/policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','DATA_ADMIN')")
    public ResponseEntity<DataRetentionPolicy> updatePolicy(
            @PathVariable UUID id, @RequestBody DataRetentionPolicy policy) {
        return ResponseEntity.ok(service.updatePolicy(id, policy));
    }

    // ========== Purge ==========

    @PostMapping("/purge")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DATA_ADMIN')")
    public ResponseEntity<Map<String, Object>> triggerPurge(@RequestParam UUID companyId) {
        List<DataRetentionLog> results = service.purgeExpiredData(companyId);
        return ResponseEntity.ok(Map.of(
                "status", "completed",
                "policiesProcessed", results.size(),
                "logs", results
        ));
    }

    // ========== Archive Logs ==========

    @GetMapping("/logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','DATA_ADMIN','AUDITOR')")
    public ResponseEntity<List<DataRetentionLog>> listLogs(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.listAllLogs(companyId));
    }

    @GetMapping("/policies/{policyId}/logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','DATA_ADMIN','AUDITOR')")
    public ResponseEntity<List<DataRetentionLog>> listLogsForPolicy(@PathVariable UUID policyId) {
        return ResponseEntity.ok(service.listLogs(policyId));
    }
}
