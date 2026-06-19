package com.uhr.compliance.controller;

import com.uhr.compliance.entity.*;
import com.uhr.compliance.service.ComplianceDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compliance/data")
@RequiredArgsConstructor
public class ComplianceDataController {

    private final ComplianceDataService service;

    // ============ Export requests ============
    @GetMapping("/exports")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<List<DataExportRequest>> listExports(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(service.listAll(status));
    }

    @GetMapping("/exports/mine")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DataExportRequest>> listMine(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID me = parseUuid(userId);
        if (me == null) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(service.listMine(me));
    }

    @GetMapping("/exports/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<List<DataExportRequest>> listPending() {
        return ResponseEntity.ok(service.listAll("PENDING"));
    }

    @PostMapping("/exports")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DataExportRequest> submitExport(@RequestBody DataExportRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submitExport(r));
    }

    @PostMapping("/exports/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<DataExportRequest> approveExport(@PathVariable UUID id,
                                                          @RequestBody(required = false) Map<String, Object> body,
                                                          @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String comments = body == null ? null : (String) body.get("comments");
        return ResponseEntity.ok(service.approveExport(id, parseUuid(userId), comments));
    }

    @PostMapping("/exports/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<DataExportRequest> rejectExport(@PathVariable UUID id,
                                                         @RequestBody(required = false) Map<String, Object> body,
                                                         @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String comments = body == null ? null : (String) body.get("comments");
        return ResponseEntity.ok(service.rejectExport(id, parseUuid(userId), comments));
    }

    // ============ DSR ============
    @GetMapping("/dsr")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<List<DataSubjectRequest>> listDsr(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(service.listDsr(status));
    }

    @GetMapping("/dsr/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DataSubjectRequest>> listDsrForEmployee(@PathVariable UUID subjectId) {
        return ResponseEntity.ok(service.listDsrForEmployee(subjectId));
    }

    @PostMapping("/dsr")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DataSubjectRequest> openDsr(@RequestBody DataSubjectRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.openDsr(r));
    }

    @PostMapping("/dsr/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<DataSubjectRequest> updateDsrStatus(@PathVariable UUID id,
                                                              @RequestBody Map<String, Object> body,
                                                              @RequestHeader(value = "X-User-Id", required = false) String userId) {
        String status = (String) body.get("status");
        String notes  = (String) body.get("notes");
        return ResponseEntity.ok(service.updateDsrStatus(id, status, parseUuid(userId), notes));
    }

    private UUID parseUuid(String s) {
        if (s == null || s.isBlank()) return null;
        try { return UUID.fromString(s); } catch (Exception e) { return null; }
    }
}
