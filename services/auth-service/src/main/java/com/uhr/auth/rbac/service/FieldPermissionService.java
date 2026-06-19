package com.uhr.auth.rbac.service;

import com.uhr.auth.rbac.entity.FieldPermission;
import com.uhr.auth.rbac.repository.FieldPermissionRepository;
import com.uhr.auth.rbac.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * CRUD facade for {@code field_permissions}. The actual masking logic
 * lives in module-services (e.g. employee-service) which read this table
 * via the API exposed by {@code FieldPermissionController}.
 */
@Service
@RequiredArgsConstructor
public class FieldPermissionService {

    private final FieldPermissionRepository repository;
    private final RoleRepository roleRepository;

    public List<FieldPermission> listForEntity(String entityType) {
        return repository.findAllByEntityType(entityType);
    }

    public List<FieldPermission> listForRole(UUID roleId) {
        return repository.findAllByRoleId(roleId);
    }

    @Transactional
    public FieldPermission upsert(UUID roleId, String entityType, String fieldName,
                                  String accessLevel, String maskPattern) {
        roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Role not found: " + roleId));
        FieldPermission row = repository.findByRoleIdAndEntityTypeAndFieldName(roleId, entityType, fieldName)
                .orElseGet(() -> {
                    FieldPermission f = new FieldPermission();
                    f.setRoleId(roleId);
                    f.setEntityType(entityType);
                    f.setFieldName(fieldName);
                    return f;
                });
        row.setAccessLevel(accessLevel);
        row.setMaskPattern(maskPattern);
        return repository.save(row);
    }

    @Transactional
    public void delete(UUID id) {
        repository.deleteById(id);
    }
}
