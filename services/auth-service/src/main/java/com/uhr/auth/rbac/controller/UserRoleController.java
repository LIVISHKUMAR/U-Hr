package com.uhr.auth.rbac.controller;

import com.uhr.auth.audit.Auditable;
import com.uhr.auth.rbac.dto.AssignRoleRequest;
import com.uhr.auth.rbac.dto.UserRoleDto;
import com.uhr.auth.rbac.entity.UserRole;
import com.uhr.auth.rbac.repository.RoleRepository;
import com.uhr.auth.rbac.repository.UserRoleRepository;
import com.uhr.auth.rbac.service.RbacService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/rbac/user-roles")
@RequiredArgsConstructor
@Auditable(action = "RBAC_USER_ROLE", module = "rbac", entityType = "UserRole")
public class UserRoleController {

    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final RbacService rbacService;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_rbac.user_role.read')")
    public List<UserRoleDto> list(@RequestParam(required = false) UUID userId) {
        List<UserRole> rows = userId != null
                ? userRoleRepository.findAllByUserId(userId)
                : userRoleRepository.findAll();
        return rows.stream().map(this::toDto).toList();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PERM_rbac.user_role.manage')")
    @Transactional
    @Auditable(action = "RBAC_USER_ROLE_ASSIGN", module = "rbac", entityType = "UserRole")
    public UserRoleDto assign(@Valid @RequestBody AssignRoleRequest req) {
        roleRepository.findById(req.roleId())
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + req.roleId()));
        UserRole ur = rbacService.assignRole(
                req.userId(), req.roleId(), req.companyId(),
                req.effectiveFrom(), req.effectiveTo(), null);
        return toDto(ur);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PERM_rbac.user_role.manage')")
    @Transactional
    @Auditable(action = "RBAC_USER_ROLE_REVOKE", module = "rbac", entityType = "UserRole")
    public ResponseEntity<Void> revoke(@PathVariable UUID id) {
        if (!userRoleRepository.existsById(id)) {
            throw new IllegalArgumentException("User-role assignment not found: " + id);
        }
        userRoleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/by-user/{userId}")
    @PreAuthorize("hasAuthority('PERM_rbac.user_role.manage')")
    @Transactional
    public ResponseEntity<Void> revokeAll(@PathVariable UUID userId) {
        userRoleRepository.deleteAllByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    private UserRoleDto toDto(UserRole ur) {
        return new UserRoleDto(ur.getId(), ur.getUserId(), ur.getRoleId(), ur.getCompanyId(),
                ur.getEffectiveFrom(), ur.getEffectiveTo(), ur.getAssignedBy(),
                ur.getIsActive() == null || Boolean.TRUE.equals(ur.getIsActive()));
    }
}
