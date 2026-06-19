package com.uhr.employee.controller;

import com.uhr.employee.entity.*;
import com.uhr.employee.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService service;

    // ============ Documents ============
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Document>> list(@RequestParam(required = false) UUID companyId,
                                                @RequestParam(required = false) String status) {
        return ResponseEntity.ok(service.list(companyId, status));
    }

    @GetMapping("/owner/{ownerEmployeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Document>> listByOwner(@PathVariable UUID ownerEmployeeId) {
        return ResponseEntity.ok(service.listForOwner(ownerEmployeeId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Document> get(@PathVariable UUID id) { return ResponseEntity.ok(service.get(id)); }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Document> create(@RequestBody Document doc,
                                            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID actor = parseUuid(userId);
        if (doc.getCreatedBy() == null) doc.setCreatedBy(actor);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(doc, actor));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Document> update(@PathVariable UUID id,
                                            @RequestBody Document patch,
                                            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ResponseEntity.ok(service.update(id, patch, parseUuid(userId)));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> archive(@PathVariable UUID id,
                                        @RequestHeader(value = "X-User-Id", required = false) String userId) {
        service.archive(id, parseUuid(userId));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable UUID id,
                                       @RequestHeader(value = "X-User-Id", required = false) String userId) {
        service.delete(id, parseUuid(userId));
        return ResponseEntity.noContent().build();
    }

    // ============ Versions ============
    @GetMapping("/{id}/versions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DocumentVersion>> listVersions(@PathVariable UUID id) {
        return ResponseEntity.ok(service.listVersions(id));
    }

    @PostMapping("/{id}/versions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<DocumentVersion> addVersion(@PathVariable UUID id,
                                                       @RequestBody DocumentVersion v,
                                                       @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addVersion(id, v, parseUuid(userId)));
    }

    // ============ Access ============
    @GetMapping("/{id}/access")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DocumentAccess>> listAccess(@PathVariable UUID id) {
        return ResponseEntity.ok(service.listAccess(id));
    }

    @GetMapping("/access/user/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DocumentAccess>> listAccessForUser(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.listAccessForUser(employeeId));
    }

    @PostMapping("/{id}/access")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<DocumentAccess> grantAccess(@PathVariable UUID id,
                                                       @RequestBody DocumentAccess access,
                                                       @RequestHeader(value = "X-User-Id", required = false) String userId) {
        access.setDocumentId(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.grantAccess(access, parseUuid(userId)));
    }

    @DeleteMapping("/{id}/access/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Void> revokeAccess(@PathVariable UUID id,
                                              @PathVariable UUID employeeId,
                                              @RequestHeader(value = "X-User-Id", required = false) String userId) {
        service.revokeAccess(id, employeeId, parseUuid(userId));
        return ResponseEntity.noContent().build();
    }

    // ============ Audit ============
    @GetMapping("/{id}/audit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<List<DocumentAuditLog>> auditForDoc(@PathVariable UUID id) {
        return ResponseEntity.ok(service.auditForDocument(id));
    }

    // ============ Expiry scan ============
    @GetMapping("/expiring")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Document>> expiring(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(service.findExpiringWithin(days));
    }

    // ============ Download stub (returns storage_path) ============
    @GetMapping("/{id}/download")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> download(@PathVariable UUID id) {
        Document d = service.get(id);
        return ResponseEntity.ok(Map.of(
            "id", d.getId(),
            "name", d.getName(),
            "version", d.getCurrentVersion(),
            "contentType", d.getContentType() != null ? d.getContentType() : "application/octet-stream",
            "storageProvider", d.getStorageProvider(),
            "storagePath", d.getStoragePath() != null ? d.getStoragePath() : "",
            "sizeBytes", d.getSizeBytes() != null ? d.getSizeBytes() : 0
        ));
    }

    private UUID parseUuid(String s) {
        if (s == null || s.isBlank()) return null;
        try { return UUID.fromString(s); } catch (Exception e) { return null; }
    }
}
