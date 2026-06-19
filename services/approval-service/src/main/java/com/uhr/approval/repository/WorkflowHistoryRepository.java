package com.uhr.approval.repository;

import com.uhr.approval.entity.WorkflowHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowHistoryRepository extends JpaRepository<WorkflowHistory, UUID> {
    List<WorkflowHistory> findByApprovalRequestIdOrderByCreatedAtAsc(UUID approvalRequestId);
    List<WorkflowHistory> findByStepIdOrderByCreatedAtAsc(UUID stepId);
}
