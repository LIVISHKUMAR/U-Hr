package com.uhr.auth.rbac.controller;

import com.uhr.auth.rbac.dto.FieldPermissionDto;
import com.uhr.auth.rbac.dto.UpsertFieldPermissionRequest;
import com.uhr.auth.rbac.entity.FieldPermission;
import com.uhr.auth.rbac.service.FieldPermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/rbac/field-permissions")
@RequiredArgsConstructor
public class FieldPermissionController {

    private final FieldPermissionService service;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_rbac.field.read')")
    public List<FieldPermissionDto> list(@RequestParam(required = false) String entityType,
                                         @RequestParam(required = false) UUID roleId) {
        if (entityType != null) return service.listForEntity(entityType).stream().map(this::toDto).toList();
        if (roleId != null) return service.listForRole(roleId).stream().map(this::toDto).toList();
        return List.of();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_rbac.field.manage')")
    public FieldPermissionDto upsert(@Valid @RequestBody UpsertFieldPermissionRequest req) {
        FieldPermission fp = service.upsert(req.roleId(), req.entityType(), req.fieldName(),
                req.accessLevel(), req.maskPattern());
        return toDto(fp);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.field.manage')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private FieldPermissionDto toDto(FieldPermission fp) {
        return new FieldPermissionDto(fp.getId(), fp.getRoleId(), fp.getEntityType(), fp.getFieldName(),
                fp.getAccessLevel(), fp.getMaskPattern());
    }
}
