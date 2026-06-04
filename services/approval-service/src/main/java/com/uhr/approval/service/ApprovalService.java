package com.uhr.approval.service;

import com.uhr.approval.dto.DecisionRequest;
import com.uhr.approval.dto.SubmitRequest;
import com.uhr.approval.entity.ApprovalRequest;
import com.uhr.approval.entity.ApprovalStep;
import com.uhr.approval.entity.ApprovalWorkflow;
import com.uhr.approval.repository.ApprovalRequestRepository;
import com.uhr.approval.repository.ApprovalStepRepository;
import com.uhr.approval.repository.ApprovalWorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalRequestRepository requestRepo;
    private final ApprovalStepRepository stepRepo;
    private final ApprovalWorkflowRepository workflowRepo;

    @Transactional
    public ApprovalRequest submit(SubmitRequest req, UUID requesterId, String requesterName, String requesterRole) {
        ApprovalWorkflow workflow = workflowRepo.findByWorkflowKey(req.workflowKey())
                .orElseThrow(() -> new RuntimeException("Workflow not found: " + req.workflowKey()));

        ApprovalRequest request = new ApprovalRequest();
        request.setSourceService(workflow.getEntityType().split("\\.")[0]);
        request.setEntityType(req.entityType());
        request.setEntityId(req.entityId());
        request.setRequesterId(requesterId);
        request.setRequesterName(requesterName);
        request.setRequesterRole(requesterRole);
        request.setWorkflowType(workflow.getWorkflowType());
        request.setSummary(req.summary());
        request.setPayload(req.payload());
        request.setPriority(req.priority() != null ? req.priority() : "NORMAL");
        request.setStatus("PENDING");
        request.setCurrentLevel(0);

        ApprovalRequest saved = requestRepo.save(request);

        String[] roles = workflow.getApproverChain().split(",");
        request.setTotalLevels(roles.length);

        for (int i = 0; i < roles.length; i++) {
            ApprovalStep step = new ApprovalStep();
            step.setApprovalRequestId(saved.getId());
            step.setStepNumber(i + 1);
            step.setApproverRole(roles[i].trim());
            step.setStatus(i == 0 ? "PENDING" : "WAITING");
            if (workflow.getSlaHours() != null) {
                step.setDueDate(LocalDateTime.now().plusHours(workflow.getSlaHours()));
            }
            stepRepo.save(step);
        }
        return requestRepo.save(saved);
    }

    @Transactional
    public ApprovalRequest decide(UUID requestId, DecisionRequest decision) {
        ApprovalRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Approval request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Request is not pending: " + request.getStatus());
        }

        List<ApprovalStep> steps = stepRepo.findByApprovalRequestIdOrderByStepNumberAsc(requestId);
        ApprovalStep currentStep = steps.stream()
                .filter(s -> "PENDING".equals(s.getStatus()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No pending step found"));

        if (!currentStep.getApproverRole().equals(decision.approverId())
                && !currentStep.getApproverRole().equals("ANY")) {
            throw new RuntimeException("Approver role mismatch: expected " + currentStep.getApproverRole());
        }

        currentStep.setApproverId(decision.approverId());
        currentStep.setApproverName(decision.approverName());
        currentStep.setDecision(decision.decision());
        currentStep.setComments(decision.comments());
        currentStep.setDecidedAt(LocalDateTime.now());
        currentStep.setStatus(decision.decision().toUpperCase());

        if ("REJECTED".equalsIgnoreCase(decision.decision())
                || "REJECT".equalsIgnoreCase(decision.decision())) {
            request.setStatus("REJECTED");
            request.setCompletedAt(LocalDateTime.now());
            markSubsequentStepsAsCancelled(steps, currentStep.getStepNumber());
        } else if ("APPROVED".equalsIgnoreCase(decision.decision())
                || "APPROVE".equalsIgnoreCase(decision.decision())) {
            if (currentStep.getStepNumber().equals(request.getTotalLevels())) {
                request.setStatus("APPROVED");
                request.setCompletedAt(LocalDateTime.now());
                request.setCurrentLevel(request.getTotalLevels());
            } else {
                ApprovalStep next = steps.get(currentStep.getStepNumber());
                next.setStatus("PENDING");
                request.setCurrentLevel(currentStep.getStepNumber());
            }
        }
        return requestRepo.save(request);
    }

    private void markSubsequentStepsAsCancelled(List<ApprovalStep> steps, Integer currentStepNumber) {
        steps.stream()
                .filter(s -> s.getStepNumber() > currentStepNumber)
                .forEach(s -> s.setStatus("CANCELLED"));
    }

    public List<ApprovalRequest> getPending() {
        return requestRepo.findByStatus("PENDING");
    }

    public List<ApprovalRequest> getByRequester(UUID requesterId) {
        return requestRepo.findByRequesterId(requesterId);
    }

    public List<ApprovalRequest> getByEntity(String entityType, UUID entityId) {
        return requestRepo.findByEntityTypeAndEntityId(entityType, entityId);
    }

    public List<ApprovalStep> getSteps(UUID requestId) {
        return stepRepo.findByApprovalRequestIdOrderByStepNumberAsc(requestId);
    }

    public List<ApprovalStep> getPendingForApprover(String approverId) {
        return stepRepo.findByApproverId(approverId).stream()
                .filter(s -> "PENDING".equals(s.getStatus()))
                .toList();
    }

    @Transactional
    public ApprovalWorkflow createWorkflow(ApprovalWorkflow workflow) {
        return workflowRepo.save(workflow);
    }

    public List<ApprovalWorkflow> getAllWorkflows() {
        return workflowRepo.findAll();
    }

    public void seedDefaultWorkflows() {
        if (workflowRepo.findByWorkflowKey("LEAVE_APPROVAL").isEmpty()) {
            ApprovalWorkflow leave = new ApprovalWorkflow();
            leave.setWorkflowKey("LEAVE_APPROVAL");
            leave.setName("Leave Application Approval");
            leave.setEntityType("LEAVE_APPLICATION");
            leave.setWorkflowType("SEQUENTIAL");
            leave.setApproverChain("MANAGER,HR_MANAGER");
            leave.setSlaHours(48);
            workflowRepo.save(leave);
        }
        if (workflowRepo.findByWorkflowKey("EXPENSE_APPROVAL").isEmpty()) {
            ApprovalWorkflow expense = new ApprovalWorkflow();
            expense.setWorkflowKey("EXPENSE_APPROVAL");
            expense.setName("Expense Reimbursement Approval");
            expense.setEntityType("EXPENSE_CLAIM");
            expense.setWorkflowType("SEQUENTIAL");
            expense.setApproverChain("MANAGER,FINANCE");
            expense.setSlaHours(72);
            workflowRepo.save(expense);
        }
        if (workflowRepo.findByWorkflowKey("SEPARATION_APPROVAL").isEmpty()) {
            ApprovalWorkflow sep = new ApprovalWorkflow();
            sep.setWorkflowKey("SEPARATION_APPROVAL");
            sep.setName("Resignation Approval");
            sep.setEntityType("SEPARATION");
            sep.setWorkflowType("SEQUENTIAL");
            sep.setApproverChain("MANAGER,HR_MANAGER,HR_DIRECTOR");
            sep.setSlaHours(96);
            workflowRepo.save(sep);
        }
    }
}
