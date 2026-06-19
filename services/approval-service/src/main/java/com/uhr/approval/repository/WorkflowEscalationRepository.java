package com.uhr.approval.repository;

import com.uhr.approval.entity.WorkflowEscalation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowEscalationRepository extends JpaRepository<WorkflowEscalation, UUID> {
    List<WorkflowEscalation> findByApprovalRequestIdOrderByEscalatedAtDesc(UUID approvalRequestId);
    List<WorkflowEscalation> findByResolvedAtIsNull();
}
