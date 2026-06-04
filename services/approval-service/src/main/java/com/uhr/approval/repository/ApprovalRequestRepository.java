package com.uhr.approval.repository;

import com.uhr.approval.entity.ApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, UUID> {
    List<ApprovalRequest> findByStatus(String status);
    List<ApprovalRequest> findByRequesterId(UUID requesterId);
    List<ApprovalRequest> findByEntityTypeAndEntityId(String entityType, UUID entityId);
    List<ApprovalRequest> findBySourceService(String sourceService);
}
