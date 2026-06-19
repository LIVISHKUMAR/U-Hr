package com.uhr.approval.repository;

import com.uhr.approval.entity.WorkflowStepTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface WorkflowStepTemplateRepository extends JpaRepository<WorkflowStepTemplate, UUID> {
    List<WorkflowStepTemplate> findByWorkflowKeyOrderByStepNumberAsc(String workflowKey);
    void deleteByWorkflowKey(String workflowKey);
}
