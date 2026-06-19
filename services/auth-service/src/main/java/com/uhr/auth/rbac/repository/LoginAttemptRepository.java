package com.uhr.auth.rbac.repository;

import com.uhr.auth.rbac.entity.LoginAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    List<LoginAttempt> findTop50ByUsernameOrderByAttemptedAtDesc(String username);
    Page<LoginAttempt> findAllByUserIdOrderByAttemptedAtDesc(UUID userId, Pageable pageable);
}
