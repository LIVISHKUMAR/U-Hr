package com.uhr.auth.rbac.repository;

import com.uhr.auth.rbac.entity.FieldPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FieldPermissionRepository extends JpaRepository<FieldPermission, UUID> {
    List<FieldPermission> findAllByRoleIdInAndEntityType(List<UUID> roleIds, String entityType);
    List<FieldPermission> findAllByEntityType(String entityType);
    List<FieldPermission> findAllByRoleId(UUID roleId);
    Optional<FieldPermission> findByRoleIdAndEntityTypeAndFieldName(UUID roleId, String entityType, String fieldName);
}
