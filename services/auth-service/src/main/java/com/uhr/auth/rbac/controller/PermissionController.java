package com.uhr.auth.rbac.controller;

import com.uhr.auth.audit.Auditable;
import com.uhr.auth.rbac.dto.PermissionDto;
import com.uhr.auth.rbac.dto.UpsertPermissionRequest;
import com.uhr.auth.rbac.entity.Permission;
import com.uhr.auth.rbac.repository.PermissionRepository;
import com.uhr.auth.rbac.repository.RolePermissionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/rbac/permissions")
@RequiredArgsConstructor
@Auditable(action = "RBAC_PERMISSION", module = "rbac", entityType = "Permission")
public class PermissionController {

    private final PermissionRepository repository;
    private final RolePermissionRepository rolePermissionRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_rbac.permission.read')")
    public List<PermissionDto> list() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.permission.read')")
    public ResponseEntity<PermissionDto> get(@PathVariable UUID id) {
        return repository.findById(id)
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_rbac.permission.manage')")
    @Auditable(action = "RBAC_PERMISSION_CREATE", module = "rbac", entityType = "Permission")
    public ResponseEntity<PermissionDto> create(@Valid @RequestBody UpsertPermissionRequest req) {
        if (repository.existsByCode(req.code())) {
            throw new IllegalArgumentException("Permission code already exists: " + req.code());
        }
        Permission p = new Permission();
        p.setCode(req.code());
        p.setResource(req.resource());
        p.setAction(req.action());
        p.setDescription(req.description());
        p.setIsSystem(false);
        return ResponseEntity.ok(toDto(repository.save(p)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.permission.manage')")
    @Auditable(action = "RBAC_PERMISSION_UPDATE", module = "rbac", entityType = "Permission")
    public PermissionDto update(@PathVariable UUID id, @Valid @RequestBody UpsertPermissionRequest req) {
        Permission p = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + id));
        p.setCode(req.code());
        p.setResource(req.resource());
        p.setAction(req.action());
        p.setDescription(req.description());
        return toDto(repository.save(p));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.permission.manage')")
    @Auditable(action = "RBAC_PERMISSION_DELETE", module = "rbac", entityType = "Permission")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        Permission p = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + id));
        if (Boolean.TRUE.equals(p.getIsSystem())) {
            throw new IllegalStateException("System permissions cannot be deleted");
        }
        rolePermissionRepository.deleteByPermissionId(id);
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private PermissionDto toDto(Permission p) {
        return new PermissionDto(p.getId(), p.getCode(), p.getResource(), p.getAction(),
                p.getDescription(), Boolean.TRUE.equals(p.getIsSystem()));
    }
}
