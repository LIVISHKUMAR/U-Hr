package com.uhr.approval.repository;

import com.uhr.approval.entity.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, UUID> {
    List<ApprovalStep> findByApprovalRequestIdOrderByStepNumberAsc(UUID approvalRequestId);
    List<ApprovalStep> findByStatus(String status);
    List<ApprovalStep> findByApproverId(String approverId);
}
