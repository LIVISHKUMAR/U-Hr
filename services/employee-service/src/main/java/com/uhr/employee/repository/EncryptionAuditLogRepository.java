package com.uhr.employee.repository;

import com.uhr.employee.entity.EncryptionAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface EncryptionAuditLogRepository extends JpaRepository<EncryptionAuditLog, UUID> {
  List<EncryptionAuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, UUID entityId);
}
