package com.uhr.approval.repository;

import com.uhr.approval.entity.ApprovalWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, UUID> {
    Optional<ApprovalWorkflow> findByWorkflowKey(String workflowKey);
    List<ApprovalWorkflow> findByEntityType(String entityType);
    List<ApprovalWorkflow> findByIsActiveTrue();
}
