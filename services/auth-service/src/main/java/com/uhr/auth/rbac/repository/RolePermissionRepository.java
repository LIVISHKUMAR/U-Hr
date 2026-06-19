package com.uhr.auth.rbac.repository;

import com.uhr.auth.rbac.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermission.PK> {

    List<RolePermission> findAllByRoleId(UUID roleId);

    void deleteAllByRoleId(UUID roleId);

    void deleteByRoleIdAndPermissionId(UUID roleId, UUID permissionId);

    @Modifying
    @Query("DELETE FROM RolePermission rp WHERE rp.permissionId = :permissionId")
    void deleteByPermissionId(@Param("permissionId") UUID permissionId);

    @Query("SELECT rp.permissionId FROM RolePermission rp WHERE rp.roleIds IN :roleIds")
    List<UUID> findPermissionIdsByRoleIds(@Param("roleIds") List<UUID> roleIds);

    @Query("SELECT rp.permissionId FROM RolePermission rp WHERE rp.roleId = :roleId")
    List<UUID> findPermissionIdsByRoleId(@Param("roleId") UUID roleId);

    /**
     * Returns the permission codes granted to the given role. Uses a JPQL
     * join through Permission because RolePermission has no entity
     * association to Permission.
     */
    @Query("""
            SELECT p.code FROM RolePermission rp, Permission p
            WHERE rp.permissionId = p.id AND rp.roleId = :roleId
            ORDER BY p.code
            """)
    List<String> findPermissionKeysByRoleId(@Param("roleId") UUID roleId);
}
