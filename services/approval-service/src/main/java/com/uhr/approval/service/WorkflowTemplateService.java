package com.uhr.approval.service;

import com.uhr.approval.entity.*;
import com.uhr.approval.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkflowTemplateService {

    private final ApprovalWorkflowRepository workflowRepo;
    private final WorkflowStepTemplateRepository stepTemplateRepo;

    // ============ Workflows ============
    public List<ApprovalWorkflow> listWorkflows() { return workflowRepo.findAll(); }
    public List<ApprovalWorkflow> listActiveWorkflows() { return workflowRepo.findAll().stream().filter(w -> Boolean.TRUE.equals(w.getIsActive())).toList(); }
    public ApprovalWorkflow getWorkflow(UUID id) { return workflowRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Workflow not found")); }
    public ApprovalWorkflow createWorkflow(ApprovalWorkflow w) { return workflowRepo.save(w); }
    public ApprovalWorkflow updateWorkflow(UUID id, ApprovalWorkflow w) {
        ApprovalWorkflow existing = getWorkflow(id);
        existing.setName(w.getName());
        existing.setDescription(w.getDescription());
        existing.setApproverChain(w.getApproverChain());
        existing.setEscalationRule(w.getEscalationRule());
        existing.setSlaHours(w.getSlaHours());
        existing.setIsActive(w.getIsActive() != null ? w.getIsActive() : true);
        return workflowRepo.save(existing);
    }
    public void deleteWorkflow(UUID id) { workflowRepo.deleteById(id); }

    // ============ Step templates ============
    public List<WorkflowStepTemplate> listStepTemplates(String workflowKey) {
        return stepTemplateRepo.findByWorkflowKeyOrderByStepNumberAsc(workflowKey);
    }

    @Transactional
    public List<WorkflowStepTemplate> replaceStepTemplates(String workflowKey, List<WorkflowStepTemplate> steps) {
        stepTemplateRepo.deleteByWorkflowKey(workflowKey);
        stepTemplateRepo.flush();
        for (int i = 0; i < steps.size(); i++) {
            WorkflowStepTemplate s = steps.get(i);
            s.setId(null);
            s.setWorkflowKey(workflowKey);
            if (s.getStepNumber() == null) s.setStepNumber(i + 1);
            if (s.getIsRequired() == null) s.setIsRequired(true);
            stepTemplateRepo.save(s);
        }
        return stepTemplateRepo.findByWorkflowKeyOrderByStepNumberAsc(workflowKey);
    }
}
