package com.uhr.auth.rbac.repository;

import com.uhr.auth.rbac.entity.AccessScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AccessScopeRepository extends JpaRepository<AccessScope, UUID> {
    List<AccessScope> findAllByUserId(UUID userId);
    List<AccessScope> findAllByRoleIdIn(List<UUID> roleIds);
}
