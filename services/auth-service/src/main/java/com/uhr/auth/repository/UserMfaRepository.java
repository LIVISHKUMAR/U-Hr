package com.uhr.auth.repository;

import com.uhr.auth.entity.UserMfa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UserMfaRepository extends JpaRepository<UserMfa, UUID> {
  Optional<UserMfa> findByUserId(UUID userId);
  boolean existsByUserIdAndIsEnabledTrue(UUID userId);
}
