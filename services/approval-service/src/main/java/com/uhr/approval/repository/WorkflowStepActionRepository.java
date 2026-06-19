package com.uhr.approval.repository;

import com.uhr.approval.entity.WorkflowStepAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WorkflowStepActionRepository extends JpaRepository<WorkflowStepAction, UUID> {
    List<WorkflowStepAction> findByStepIdOrderByCreatedAtAsc(UUID stepId);
}
