package com.uhr.employee.repository;

import com.uhr.employee.entity.DocumentAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DocumentAuditLogRepository extends JpaRepository<DocumentAuditLog, UUID> {
    List<DocumentAuditLog> findByDocumentIdOrderByOccurredAtDesc(UUID documentId);
    List<DocumentAuditLog> findByActorEmployeeIdOrderByOccurredAtDesc(UUID actorEmployeeId);
}
