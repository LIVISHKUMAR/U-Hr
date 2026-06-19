package com.uhr.approval.service;

import com.uhr.approval.dto.DecisionRequest;
import com.uhr.approval.dto.SubmitRequest;
import com.uhr.approval.entity.*;
import com.uhr.approval.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalService {

    private final ApprovalRequestRepository requestRepo;
    private final ApprovalStepRepository stepRepo;
    private final ApprovalWorkflowRepository workflowRepo;
    private final WorkflowHistoryRepository historyRepo;
    private final WorkflowStepActionRepository stepActionRepo;
    private final ApprovalDelegationRepository delegationRepo;
    private final WorkflowEscalationRepository escalationRepo;

    // --------------------- Submit ---------------------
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
        request.setSubmittedAt(LocalDateTime.now());

        ApprovalRequest saved = requestRepo.save(request);

        String[] roles = workflow.getApproverChain().split(",");
        request.setTotalLevels(roles.length);
        List<WorkflowStepAction> actions = new ArrayList<>();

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

            WorkflowHistory h = new WorkflowHistory();
            h.setApprovalRequestId(saved.getId());
            h.setStepId(step.getId());
            h.setEventType("CREATED");
            h.setActorId(requesterId);
            h.setActorName(requesterName);
            h.setActorRole(requesterRole);
            h.setFromStatus(null);
            h.setToStatus(step.getStatus());
            h.setComment("Step " + step.getStepNumber() + " queued");
            historyRepo.save(h);
        }

        // Top-level SUBMITTED event
        WorkflowHistory top = new WorkflowHistory();
        top.setApprovalRequestId(saved.getId());
        top.setEventType("SUBMITTED");
        top.setActorId(requesterId);
        top.setActorName(requesterName);
        top.setActorRole(requesterRole);
        top.setFromStatus(null);
        top.setToStatus("PENDING");
        top.setComment(req.summary());
        historyRepo.save(top);

        return requestRepo.save(saved);
    }

    // --------------------- Decide ---------------------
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

        UUID actorId = parseUuid(decision.approverId());
        String actorName = decision.approverName() == null ? "system" : decision.approverName();
        String actorRole = currentStep.getApproverRole();
        String fromStatus = currentStep.getStatus();
        String fromRequestStatus = request.getStatus();

        currentStep.setApproverId(decision.approverId());
        currentStep.setApproverName(decision.approverName());
        currentStep.setDecision(decision.decision());
        currentStep.setComments(decision.comments());
        currentStep.setDecidedAt(LocalDateTime.now());

        WorkflowStepAction action = new WorkflowStepAction();
        action.setStepId(currentStep.getId());
        action.setActorId(actorId);
        action.setActorName(actorName);
        action.setAction(decision.decision());
        action.setComment(decision.comments());
        stepActionRepo.save(action);

        if ("REJECTED".equalsIgnoreCase(decision.decision())
                || "REJECT".equalsIgnoreCase(decision.decision())) {
            currentStep.setStatus("REJECTED");
            request.setStatus("REJECTED");
            request.setCompletedAt(LocalDateTime.now());
            request.setFinalDecisionBy(actorId);
            request.setFinalDecisionAt(LocalDateTime.now());
            markSubsequentStepsAsCancelled(steps, currentStep.getStepNumber());

            recordHistory(request.getId(), currentStep.getId(), "STEP_REJECTED",
                    actorId, actorName, actorRole, fromStatus, "REJECTED", decision.comments(), null);
            recordHistory(request.getId(), null, "COMPLETED",
                    actorId, actorName, actorRole, fromRequestStatus, "REJECTED",
                    "Request rejected at step " + currentStep.getStepNumber(), null);
        } else if ("APPROVED".equalsIgnoreCase(decision.decision())
                || "APPROVE".equalsIgnoreCase(decision.decision())) {
            currentStep.setStatus("APPROVED");
            recordHistory(request.getId(), currentStep.getId(), "STEP_APPROVED",
                    actorId, actorName, actorRole, fromStatus, "APPROVED", decision.comments(), null);
            if (currentStep.getStepNumber().equals(request.getTotalLevels())) {
                request.setStatus("APPROVED");
                request.setCompletedAt(LocalDateTime.now());
                request.setCurrentLevel(request.getTotalLevels());
                request.setFinalDecisionBy(actorId);
                request.setFinalDecisionAt(LocalDateTime.now());
                recordHistory(request.getId(), null, "COMPLETED",
                        actorId, actorName, actorRole, fromRequestStatus, "APPROVED",
                        "Request fully approved", null);
            } else {
                ApprovalStep next = steps.get(currentStep.getStepNumber());
                next.setStatus("PENDING");
                request.setCurrentLevel(currentStep.getStepNumber());
                recordHistory(request.getId(), next.getId(), "STEP_PENDING",
                        actorId, actorName, currentStep.getApproverRole(),
                        next.getStatus(), "PENDING", "Step advanced", null);
            }
        }
        return requestRepo.save(request);
    }

    private void markSubsequentStepsAsCancelled(List<ApprovalStep> steps, Integer currentStepNumber) {
        steps.stream()
                .filter(s -> s.getStepNumber() > currentStepNumber)
                .forEach(s -> {
                    s.setStatus("CANCELLED");
                    recordHistory(null, s.getId(), "STEP_CANCELLED",
                            null, null, null, s.getStatus(), "CANCELLED",
                            "Skipped because an earlier step was rejected", null);
                });
    }

    // --------------------- Cancel ---------------------
    @Transactional
    public ApprovalRequest cancel(UUID requestId, String reason) {
        ApprovalRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Approval request not found"));
        if (!"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("Only PENDING requests can be cancelled");
        }
        request.setStatus("CANCELLED");
        request.setCancelledAt(LocalDateTime.now());
        request.setCancellationReason(reason);
        stepRepo.findByApprovalRequestIdOrderByStepNumberAsc(requestId).forEach(s -> {
            if ("PENDING".equals(s.getStatus()) || "WAITING".equals(s.getStatus())) {
                s.setStatus("CANCELLED");
                recordHistory(requestId, s.getId(), "STEP_CANCELLED",
                        null, null, null, s.getStatus(), "CANCELLED", "Request cancelled", null);
            }
        });
        recordHistory(requestId, null, "COMPLETED",
                null, null, null, "PENDING", "CANCELLED", "Request cancelled: " + reason, null);
        return requestRepo.save(request);
    }

    // --------------------- Delegation ---------------------
    @Transactional
    public ApprovalStep delegateStep(UUID stepId, UUID fromUserId, UUID toUserId, String reason) {
        ApprovalStep step = stepRepo.findById(stepId)
                .orElseThrow(() -> new RuntimeException("Step not found"));
        if (!"PENDING".equals(step.getStatus())) {
            throw new RuntimeException("Only PENDING steps can be delegated");
        }
        UUID previous = step.getDelegatedFromUserId() != null ? step.getDelegatedFromUserId()
                : parseUuid(step.getApproverId());
        step.setDelegatedFromUserId(previous != null ? previous : fromUserId);
        step.setAssignedToUserId(toUserId);
        step.setApproverId(toUserId.toString());
        recordHistory(step.getApprovalRequestId(), stepId, "DELEGATED",
                fromUserId, null, step.getApproverRole(),
                step.getStatus(), step.getStatus(), reason, null);
        return stepRepo.save(step);
    }

    @Transactional
    public ApprovalDelegation createDelegation(ApprovalDelegation delegation) {
        if (delegation.getEffectiveFrom() == null) delegation.setEffectiveFrom(LocalDate.now());
        if (delegation.getEffectiveTo() == null) {
            throw new RuntimeException("effectiveTo is required");
        }
        if (delegation.getEffectiveTo().isBefore(delegation.getEffectiveFrom())) {
            throw new RuntimeException("effectiveTo must be >= effectiveFrom");
        }
        delegation.setIsActive(true);
        return delegationRepo.save(delegation);
    }

    @Transactional
    public void revokeDelegation(UUID id) {
        delegationRepo.findById(id).ifPresent(d -> {
            d.setIsActive(false);
            delegationRepo.save(d);
        });
    }

    @Transactional
    public ApprovalDelegation softRevokeDelegation(UUID id) {
        ApprovalDelegation d = delegationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Delegation not found: " + id));
        d.setIsActive(false);
        return delegationRepo.save(d);
    }

    public List<ApprovalDelegation> listAllDelegations() {
        return delegationRepo.findAll();
    }

    public List<ApprovalDelegation> listDelegationsForUser(UUID userId) {
        return delegationRepo.findByDelegatorIdAndIsActiveTrue(userId);
    }

    public List<UUID> resolveApproverChain(UUID originalApproverId, String workflowKey) {
        if (originalApproverId == null) return List.of();
        List<ApprovalDelegation> dels = delegationRepo.findActiveFor(
                originalApproverId, workflowKey, LocalDate.now());
        return dels.stream().map(ApprovalDelegation::getDelegateId).toList();
    }

    // --------------------- Comments ---------------------
    @Transactional
    public WorkflowStepAction addComment(UUID stepId, UUID actorId, String actorName, String comment) {
        WorkflowStepAction a = new WorkflowStepAction();
        a.setStepId(stepId);
        a.setActorId(actorId);
        a.setActorName(actorName);
        a.setAction("COMMENT");
        a.setComment(comment);
        WorkflowStepAction saved = stepActionRepo.save(a);
        recordHistory(null, stepId, "COMMENT_ADDED",
                actorId, actorName, null, null, null, comment, null);
        return saved;
    }

    public List<WorkflowHistory> getHistory(UUID requestId) {
        return historyRepo.findByApprovalRequestIdOrderByCreatedAtAsc(requestId);
    }

    public List<WorkflowStepAction> getStepActions(UUID stepId) {
        return stepActionRepo.findByStepIdOrderByCreatedAtAsc(stepId);
    }

    // --------------------- Escalation ---------------------
    @Transactional
    public WorkflowEscalation escalate(UUID stepId, String toRole, UUID toUser, String reason) {
        ApprovalStep step = stepRepo.findById(stepId)
                .orElseThrow(() -> new RuntimeException("Step not found"));
        WorkflowEscalation esc = new WorkflowEscalation();
        esc.setApprovalRequestId(step.getApprovalRequestId());
        esc.setStepId(stepId);
        esc.setEscalatedToRole(toRole);
        esc.setEscalatedToUser(toUser);
        esc.setReason(reason);
        step.setEscalationLevel((step.getEscalationLevel() == null ? 0 : step.getEscalationLevel()) + 1);
        stepRepo.save(step);
        recordHistory(step.getApprovalRequestId(), stepId, "ESCALATED",
                null, null, step.getApproverRole(), step.getStatus(), step.getStatus(),
                reason, null);
        return escalationRepo.save(esc);
    }

    public List<WorkflowEscalation> getOpenEscalations() {
        return escalationRepo.findByResolvedAtIsNull();
    }

    @Transactional
    public WorkflowEscalation resolveEscalation(UUID id, String resolution) {
        WorkflowEscalation esc = escalationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Escalation not found"));
        esc.setResolvedAt(LocalDateTime.now());
        esc.setResolution(resolution);
        return escalationRepo.save(esc);
    }

    // --------------------- Read helpers ---------------------
    public List<ApprovalRequest> getPending() { return requestRepo.findByStatus("PENDING"); }
    public List<ApprovalRequest> getByRequester(UUID requesterId) { return requestRepo.findByRequesterId(requesterId); }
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
    public List<ApprovalRequest> getOpen() {
        return requestRepo.findByStatus("PENDING");
    }

    // --------------------- Workflow templates ---------------------
    @Transactional
    public ApprovalWorkflow createWorkflow(ApprovalWorkflow workflow) { return workflowRepo.save(workflow); }
    public List<ApprovalWorkflow> getAllWorkflows() { return workflowRepo.findAll(); }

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
        if (workflowRepo.findByWorkflowKey("ATTENDANCE_REGULARIZATION").isEmpty()) {
            ApprovalWorkflow reg = new ApprovalWorkflow();
            reg.setWorkflowKey("ATTENDANCE_REGULARIZATION");
            reg.setName("Attendance Regularization");
            reg.setEntityType("ATTENDANCE_REGULARIZATION");
            reg.setWorkflowType("SEQUENTIAL");
            reg.setApproverChain("MANAGER,HR_EXECUTIVE");
            reg.setSlaHours(24);
            workflowRepo.save(reg);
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

    // --------------------- Helpers ---------------------
    private void recordHistory(UUID requestId, UUID stepId, String eventType,
                               UUID actorId, String actorName, String actorRole,
                               String fromStatus, String toStatus, String comment, String metadata) {
        WorkflowHistory h = new WorkflowHistory();
        h.setApprovalRequestId(requestId);
        h.setStepId(stepId);
        h.setEventType(eventType);
        h.setActorId(actorId);
        h.setActorName(actorName);
        h.setActorRole(actorRole);
        h.setFromStatus(fromStatus);
        h.setToStatus(toStatus);
        h.setComment(comment);
        h.setMetadata(metadata);
        try { historyRepo.save(h); } catch (Exception e) {
            log.warn("Failed to record workflow history (request={}, event={}): {}",
                    requestId, eventType, e.getMessage());
        }
    }

    private UUID parseUuid(String s) {
        if (s == null) return null;
        try { return UUID.fromString(s); } catch (Exception e) { return null; }
    }
}
