package com.uhr.auth.rbac.repository;

import com.uhr.auth.rbac.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {

    List<UserRole> findAllByUserId(UUID userId);

    List<UserRole> findAllByRoleId(UUID roleId);

    Optional<UserRole> findByUserIdAndRoleIdAndCompanyId(UUID userId, UUID roleId, UUID companyId);

    @Modifying
    @Query("DELETE FROM UserRole ur WHERE ur.userId = :userId")
    void deleteAllByUserId(@Param("userId") UUID userId);

    /**
     * Returns every active role currently in-effect for a user (effective_from <= today,
     * effective_to is null or >= today, is_active=true).
     */
    @Query("""
            SELECT ur FROM UserRole ur
            WHERE ur.userId = :userId
              AND ur.isActive = true
              AND ur.effectiveFrom <= :today
              AND (ur.effectiveTo IS NULL OR ur.effectiveTo >= :today)
            """)
    List<UserRole> findEffective(@Param("userId") UUID userId, @Param("today") LocalDate today);

    default List<UserRole> findEffectiveForUser(UUID userId) {
        return findEffective(userId, LocalDate.now());
    }
}
