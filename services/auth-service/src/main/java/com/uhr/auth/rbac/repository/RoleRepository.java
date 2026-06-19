package com.uhr.auth.rbac.repository;

import com.uhr.auth.rbac.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByCodeAndCompanyIdIsNull(String code);
    Optional<Role> findByCodeAndCompanyId(String code, UUID companyId);
    List<Role> findAllByCompanyIdIsNullOrCompanyId(UUID companyId);
    boolean existsByCodeAndCompanyIdIsNull(String code);
    boolean existsByCodeAndCompanyId(String code, UUID companyId);
}
