package com.uhr.auth.rbac.service;

import com.uhr.auth.entity.User;
import com.uhr.auth.rbac.dto.UserRbacContext;
import com.uhr.auth.rbac.entity.*;
import com.uhr.auth.rbac.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregator service that resolves the full RBAC context (effective roles
 * and granted permissions) for a {@link User}. When the
 * {@code feature.rbac.v2} flag is OFF the context is built purely from the
 * legacy {@code users.role} column so existing services keep working.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RbacService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final FeatureFlagService featureFlagService;

    /**
     * Returns the effective RBAC context for the given user.
     * Always populates {@link UserRbacContext#legacyRole()}; populates
     * {@code roles}/{@code permissions} from the new tables when the flag
     * is on, otherwise derives them from {@code legacyRole}.
     */
    @Transactional(readOnly = true)
    public UserRbacContext contextFor(User user) {
        if (user == null) return new UserRbacContext(null, null, List.of(), List.of());
        String legacy = user.getRole();
        boolean v2 = featureFlagService.isEnabled(FeatureFlagService.RBAC_V2);

        if (!v2) {
            // Legacy mode: a single role, no extra permissions
            return new UserRbacContext(
                    user.getId(),
                    legacy,
                    legacy != null ? List.of(legacy) : List.of(),
                    List.of()
            );
        }

        // RBAC v2 mode: union of legacy role + all effective user_roles
        List<UserRole> effective = userRoleRepository.findEffectiveForUser(user.getId());
        List<UUID> roleIds = effective.stream().map(UserRole::getRoleId).toList();

        // Collect role codes (effective + legacy)
        Set<String> roleCodes = new LinkedHashSet<>();
        if (legacy != null) roleCodes.add(legacy);
        if (!roleIds.isEmpty()) {
            roleRepository.findAllById(roleIds).forEach(r -> roleCodes.add(r.getCode()));
        }
        // Resolve the legacy role's id (if any) so its permissions are also loaded
        if (legacy != null) {
            roleRepository.findByCodeAndCompanyIdIsNull(legacy).ifPresent(r -> {
                if (!roleIds.contains(r.getId())) {
                    List<UUID> mutable = new ArrayList<>(roleIds);
                    mutable.add(r.getId());
                    loadPermissionsInto(mutable, roleCodes);
                }
            });
        }

        List<String> permissionCodes = roleIds.isEmpty()
                ? loadLegacyPermissions(legacy)
                : loadPermissionCodes(unionWithLegacyRoleId(roleIds, legacy));

        return new UserRbacContext(
                user.getId(),
                legacy,
                List.copyOf(roleCodes),
                permissionCodes
        );
    }

    private List<UUID> unionWithLegacyRoleId(List<UUID> roleIds, String legacy) {
        if (legacy == null) return roleIds;
        Optional<Role> legacyRole = roleRepository.findByCodeAndCompanyIdIsNull(legacy);
        if (legacyRole.isEmpty() || roleIds.contains(legacyRole.get().getId())) return roleIds;
        List<UUID> result = new ArrayList<>(roleIds);
        result.add(legacyRole.get().getId());
        return result;
    }

    private List<String> loadLegacyPermissions(String legacy) {
        if (legacy == null) return List.of();
        return roleRepository.findByCodeAndCompanyIdIsNull(legacy)
                .map(r -> loadPermissionCodes(List.of(r.getId())))
                .orElse(List.of());
    }

    private List<String> loadPermissionCodes(List<UUID> roleIds) {
        if (roleIds.isEmpty()) return List.of();
        List<UUID> permIds = rolePermissionRepository.findPermissionIdsByRoleIds(roleIds);
        if (permIds.isEmpty()) return List.of();
        return permissionRepository.findAllById(permIds).stream()
                .map(Permission::getCode)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private void loadPermissionsInto(List<UUID> roleIds, Set<String> codes) {
        // helper kept for readability; no longer used directly but retained for future grouping
        roleRepository.findAllById(roleIds).forEach(r -> codes.add(r.getCode()));
    }

    // ---------- Role management ----------

    @Transactional
    public Role createRole(Role role, List<String> permissionCodes) {
        Role saved = roleRepository.save(role);
        if (permissionCodes != null) replacePermissions(saved.getId(), permissionCodes);
        return saved;
    }

    @Transactional
    public Role updateRole(UUID id, Role patch, List<String> permissionCodes) {
        Role existing = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        Role saved = roleRepository.save(existing);
        if (permissionCodes != null) replacePermissions(saved.getId(), permissionCodes);
        return saved;
    }

    @Transactional
    public void deleteRole(UUID id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + id));
        if (Boolean.TRUE.equals(role.getIsSystem())) {
            throw new IllegalStateException("System roles cannot be deleted");
        }
        rolePermissionRepository.deleteAllByRoleId(id);
        roleRepository.deleteById(id);
    }

    @Transactional
    public void replacePermissions(UUID roleId, List<String> permissionCodes) {
        rolePermissionRepository.deleteAllByRoleId(roleId);
        if (permissionCodes == null || permissionCodes.isEmpty()) return;
        for (String code : permissionCodes) {
            permissionRepository.findByCode(code).ifPresent(p -> rolePermissionRepository.save(
                    RolePermission.builder()
                            .roleId(roleId)
                            .permissionId(p.getId())
                            .build()));
        }
    }

    public List<String> permissionCodesForRole(UUID roleId) {
        List<UUID> ids = rolePermissionRepository.findAllByRoleId(roleId).stream()
                .map(RolePermission::getPermissionId).toList();
        return permissionRepository.findAllById(ids).stream()
                .map(Permission::getCode).sorted().toList();
    }

    // ---------- User-role assignment ----------

    @Transactional
    public UserRole assignRole(UUID userId, UUID roleId, UUID companyId,
                               LocalDate effectiveFrom, LocalDate effectiveTo, UUID assignedBy) {
        return userRoleRepository.findByUserIdAndRoleIdAndCompanyId(userId, roleId, companyId)
                .map(ur -> {
                    ur.setIsActive(true);
                    ur.setEffectiveFrom(effectiveFrom != null ? effectiveFrom : LocalDate.now());
                    ur.setEffectiveTo(effectiveTo);
                    ur.setAssignedBy(assignedBy);
                    return userRoleRepository.save(ur);
                })
                .orElseGet(() -> userRoleRepository.save(UserRole.builder()
                        .userId(userId)
                        .roleId(roleId)
                        .companyId(companyId)
                        .effectiveFrom(effectiveFrom != null ? effectiveFrom : LocalDate.now())
                        .effectiveTo(effectiveTo)
                        .assignedBy(assignedBy)
                        .isActive(true)
                        .build()));
    }

    @Transactional
    public void revokeRole(UUID userRoleId) {
        UserRole ur = userRoleRepository.findById(userRoleId)
                .orElseThrow(() -> new IllegalArgumentException("UserRole not found: " + userRoleId));
        ur.setIsActive(false);
        ur.setEffectiveTo(LocalDate.now());
        userRoleRepository.save(ur);
    }
}
