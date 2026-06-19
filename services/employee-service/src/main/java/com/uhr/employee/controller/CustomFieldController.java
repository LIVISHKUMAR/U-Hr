package com.uhr.employee.controller;

import com.uhr.employee.entity.EntityCustomFieldDef;
import com.uhr.employee.entity.EntityCustomFieldValue;
import com.uhr.employee.service.CustomFieldService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Phase 2.0: CRUD for custom-field definitions + values.
 */
@RestController
@RequestMapping("/api/v1/custom-fields")
@RequiredArgsConstructor
public class CustomFieldController {

    private final CustomFieldService service;

    // ---- Definitions ----
    @GetMapping("/definitions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<EntityCustomFieldDef>> list(
            @RequestParam String entityType,
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        return ResponseEntity.ok(service.listDefinitions(entityType, activeOnly));
    }

    @PostMapping("/definitions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<EntityCustomFieldDef> create(@RequestBody EntityCustomFieldDef def) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDefinition(def));
    }

    @PutMapping("/definitions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<EntityCustomFieldDef> update(@PathVariable UUID id,
                                                       @RequestBody EntityCustomFieldDef patch) {
        return ResponseEntity.ok(service.updateDefinition(id, patch));
    }

    @DeleteMapping("/definitions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deleteDefinition(@PathVariable UUID id) {
        service.deleteDefinition(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Values ----
    @GetMapping("/values")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> values(@RequestParam UUID entityId) {
        return ResponseEntity.ok(service.valuesAsMap(entityId));
    }

    @PostMapping("/values")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EntityCustomFieldValue> set(
            @RequestParam UUID fieldId,
            @RequestParam UUID entityId,
            @RequestBody Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.setValue(fieldId, entityId, body.get("value")));
    }

    @PostMapping("/values/bulk")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> setBulk(
            @RequestParam UUID entityId,
            @RequestBody Map<String, Object> body) {
        service.setBulkValues(entityId, body);
        return ResponseEntity.ok(Map.of("status", "ok", "entityId", entityId));
    }

    @DeleteMapping("/values")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteValue(
            @RequestParam UUID fieldId,
            @RequestParam UUID entityId) {
        service.deleteValue(fieldId, entityId);
        return ResponseEntity.noContent().build();
    }
}
