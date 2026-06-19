package com.uhr.auth.rbac.controller;

import com.uhr.auth.audit.Auditable;
import com.uhr.auth.rbac.dto.RoleDto;
import com.uhr.auth.rbac.dto.UpsertRoleRequest;
import com.uhr.auth.rbac.entity.Permission;
import com.uhr.auth.rbac.entity.Role;
import com.uhr.auth.rbac.entity.RolePermission;
import com.uhr.auth.rbac.repository.PermissionRepository;
import com.uhr.auth.rbac.repository.RolePermissionRepository;
import com.uhr.auth.rbac.repository.RoleRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/rbac/roles")
@RequiredArgsConstructor
@Auditable(action = "RBAC_ROLE", module = "rbac", entityType = "Role")
public class RoleController {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_rbac.role.read')")
    public List<RoleDto> list() {
        return roleRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.role.read')")
    public ResponseEntity<RoleDto> get(@PathVariable UUID id) {
        return roleRepository.findById(id)
                .map(this::toDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_rbac.role.manage')")
    @Transactional
    @Auditable(action = "RBAC_ROLE_CREATE", module = "rbac", entityType = "Role")
    public RoleDto create(@Valid @RequestBody UpsertRoleRequest req) {
        if (roleRepository.existsByCodeAndCompanyIdIsNull(req.code())
                || (req.companyId() != null && roleRepository.existsByCodeAndCompanyId(req.code(), req.companyId()))) {
            throw new IllegalArgumentException("Role code already exists: " + req.code());
        }
        Role r = new Role();
        r.setCode(req.code());
        r.setName(req.name());
        r.setDescription(req.description());
        r.setCompanyId(req.companyId());
        r.setIsSystem(false);
        r.setIsActive(req.isActive() == null ? Boolean.TRUE : req.isActive());
        Role saved = roleRepository.save(r);
        replacePermissions(saved.getId(), req.permissionCodes());
        return toDto(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.role.manage')")
    @Transactional
    @Auditable(action = "RBAC_ROLE_UPDATE", module = "rbac", entityType = "Role")
    public RoleDto update(@PathVariable UUID id, @Valid @RequestBody UpsertRoleRequest req) {
        Role r = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        if (Boolean.TRUE.equals(r.getIsSystem())) {
            throw new IllegalStateException("System roles cannot be renamed");
        }
        r.setName(req.name());
        r.setDescription(req.description());
        if (req.isActive() != null) r.setIsActive(req.isActive());
        roleRepository.save(r);
        replacePermissions(id, req.permissionCodes());
        return toDto(r);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.role.manage')")
    @Transactional
    @Auditable(action = "RBAC_ROLE_DELETE", module = "rbac", entityType = "Role")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        Role r = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        if (Boolean.TRUE.equals(r.getIsSystem())) {
            throw new IllegalStateException("System roles cannot be deleted");
        }
        rolePermissionRepository.deleteAllByRoleId(id);
        roleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('PERM_rbac.role.read')")
    public List<String> permissionsOf(@PathVariable UUID id) {
        return rolePermissionRepository.findPermissionKeysByRoleId(id);
    }

    private void replacePermissions(UUID roleId, List<String> permissionCodes) {
        rolePermissionRepository.deleteAllByRoleId(roleId);
        if (permissionCodes == null || permissionCodes.isEmpty()) return;
        Set<UUID> existing = permissionRepository.findAllById(
                permissionCodes.stream().map(c -> permissionRepository.findByCode(c).map(Permission::getId).orElse(null))
                        .filter(java.util.Objects::nonNull)
                        .toList()
        ).stream().map(Permission::getId).collect(Collectors.toSet());
        for (String code : permissionCodes) {
            Permission p = permissionRepository.findByCode(code)
                    .orElseThrow(() -> new IllegalArgumentException("Permission not found: " + code));
            if (!existing.contains(p.getId())) {
                throw new IllegalArgumentException("Permission not found: " + code);
            }
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(p.getId());
            rolePermissionRepository.save(rp);
        }
    }

    private RoleDto toDto(Role r) {
        return new RoleDto(r.getId(), r.getCompanyId(), r.getCode(), r.getName(), r.getDescription(),
                Boolean.TRUE.equals(r.getIsSystem()),
                r.getIsActive() == null || Boolean.TRUE.equals(r.getIsActive()),
                rolePermissionRepository.findPermissionKeysByRoleId(r.getId()),
                r.getCreatedAt(), r.getUpdatedAt());
    }
}
