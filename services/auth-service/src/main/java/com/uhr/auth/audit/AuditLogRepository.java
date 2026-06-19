package com.uhr.auth.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    Page<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<AuditLog> findTop100ByActorUsernameOrderByCreatedAtDesc(String actorUsername);

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:actorUsername IS NULL OR a.actorUsername = :actorUsername)
              AND (:module IS NULL OR a.module = :module)
              AND (:action IS NULL OR a.action = :action)
              AND (:outcome IS NULL OR a.outcome = :outcome)
              AND (:entityType IS NULL OR a.entityType = :entityType)
              AND (:entityId IS NULL OR a.entityId = :entityId)
              AND (:since IS NULL OR a.createdAt >= :since)
              AND (:until IS NULL OR a.createdAt < :until)
            ORDER BY a.createdAt DESC
            """)
    Page<AuditLog> search(@Param("actorUsername") String actorUsername,
                          @Param("module") String module,
                          @Param("action") String action,
                          @Param("outcome") String outcome,
                          @Param("entityType") String entityType,
                          @Param("entityId") UUID entityId,
                          @Param("since") Instant since,
                          @Param("until") Instant until,
                          Pageable pageable);
}
