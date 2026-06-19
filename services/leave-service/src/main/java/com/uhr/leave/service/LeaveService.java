package com.uhr.leave.service;

import com.uhr.leave.dto.LeaveApplicationRequest;
import com.uhr.leave.dto.LeaveBalanceSummary;
import com.uhr.leave.dto.LeaveMapper;
import com.uhr.leave.dto.LeavePolicyEvaluationResult;
import com.uhr.leave.entity.*;
import com.uhr.leave.integration.ApprovalClient;
import com.uhr.leave.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveService {
    private final LeaveTypeRepository leaveTypeRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveApplicationRepository applicationRepo;
    private final HolidayService holidayService;
    private final LeavePolicyService policyService;
    private final AccrualService accrualService;
    private final ApprovalClient approvalClient;

    public List<LeaveType> findAllLeaveTypes() { return leaveTypeRepo.findAll(); }
    public LeaveType findLeaveTypeById(UUID id) { return leaveTypeRepo.findById(id).orElseThrow(() -> new RuntimeException("Leave type not found")); }
    @Transactional
    public LeaveType createLeaveType(LeaveType type) { return leaveTypeRepo.save(type); }
    @Transactional
    public LeaveType updateLeaveType(UUID id, LeaveType updated) {
        LeaveType existing = findLeaveTypeById(id);
        existing.setName(updated.getName());
        existing.setCode(updated.getCode());
        existing.setDescription(updated.getDescription());
        existing.setAnnualEntitlement(updated.getAnnualEntitlement());
        existing.setCarryForwardAllowed(updated.getCarryForwardAllowed());
        existing.setMaxCarryForwardDays(updated.getMaxCarryForwardDays());
        existing.setEncashmentAllowed(updated.getEncashmentAllowed());
        existing.setAccrualRule(updated.getAccrualRule());
        existing.setMinDaysPerRequest(updated.getMinDaysPerRequest());
        existing.setMaxDaysPerRequest(updated.getMaxDaysPerRequest());
        existing.setRequiresDocument(updated.getRequiresDocument());
        existing.setApplicableGender(updated.getApplicableGender());
        existing.setApplicableEmploymentTypes(updated.getApplicableEmploymentTypes());
        existing.setIsActive(updated.getIsActive());
        existing.setCompanyId(updated.getCompanyId());
        return leaveTypeRepo.save(existing);
    }

    public List<LeaveBalance> getBalance(UUID employeeId) { return balanceRepo.findByEmployeeId(employeeId); }

    public List<LeaveBalanceSummary> getBalanceSummary(UUID employeeId) {
        return balanceRepo.findByEmployeeId(employeeId).stream()
                .map(b -> {
                    LeaveType type = leaveTypeRepo.findById(b.getLeaveTypeId()).orElse(null);
                    String code = type == null ? null : type.getCode();
                    String name = type == null ? null : type.getName();
                    return LeaveMapper.toSummary(b, code, name);
                })
                .toList();
    }

    /**
     * Backwards-compatible apply() — accepts the existing entity shape used
     * by the legacy controller.
     */
    @Transactional
    public LeaveApplication apply(LeaveApplication app) {
        return applyFromRequest(new LeaveApplicationRequest(
                app.getEmployeeId(),
                app.getLeaveTypeId(),
                app.getFromDate(),
                app.getToDate(),
                app.getReason(),
                app.getContactDuringLeave(),
                app.getDocumentUrl(),
                null,
                app.getPolicyId()
        ), null);
    }

    /**
     * New flow that:
     *   1. resolves policy + calendar for the employee,
     *   2. evaluates policy + computes working/holiday days,
     *   3. reserves balance,
     *   4. submits an approval request to approval-service,
     *   5. links the approval id back to the leave application.
     */
    @Transactional
    public LeaveApplication applyFromRequest(LeaveApplicationRequest req, String authHeader) {
        LeaveType type = findLeaveTypeById(req.leaveTypeId());
        UUID calendarId = holidayService.findOrCreateDefault(type.getCompanyId()).getId();
        LeavePolicy policy = policyService.resolvePolicy(
                req.employeeId(), null, type.getCompanyId(), req.leaveTypeId());
        LeavePolicyEvaluationResult eval = policyService.evaluate(
                policy, calendarId, req.fromDate(), req.toDate());
        if (!eval.allowed()) {
            throw new RuntimeException("Policy violation: " + eval.reason());
        }
        if (Boolean.TRUE.equals(eval.requiresDocument())
                && (req.documentUrl() == null || req.documentUrl().isBlank())) {
            throw new RuntimeException("Document is required for this leave request");
        }

        int year = req.fromDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(req.employeeId(), req.leaveTypeId(), year)
                .orElseGet(() -> {
                    LeaveBalance b = new LeaveBalance();
                    b.setEmployeeId(req.employeeId());
                    b.setLeaveTypeId(req.leaveTypeId());
                    b.setYear(year);
                    b.setOpeningBalance(BigDecimal.ZERO);
                    b.setAccruedBalance(BigDecimal.ZERO);
                    b.setAvailedBalance(BigDecimal.ZERO);
                    b.setAvailableBalance(policy != null && policy.getAnnualEntitlement() != null
                            ? policy.getAnnualEntitlement() : BigDecimal.ZERO);
                    b.setCarryForwarded(BigDecimal.ZERO);
                    b.setEncashed(BigDecimal.ZERO);
                    return b;
                });
        if (balance.getAvailableBalance().compareTo(BigDecimal.valueOf(eval.workingDays())) < 0) {
            throw new RuntimeException("Insufficient leave balance (available="
                    + balance.getAvailableBalance() + ", requested=" + eval.workingDays() + ")");
        }
        balance.setAvailableBalance(balance.getAvailableBalance().subtract(BigDecimal.valueOf(eval.workingDays())));
        if (policy != null) balance.setPolicyId(policy.getId());
        balanceRepo.save(balance);

        LeaveApplication app = LeaveMapper.toEntity(req);
        app.setNumberOfDays(eval.workingDays());
        app.setWorkingDays(eval.workingDays());
        app.setHolidayDays(eval.holidayDays());
        if (policy != null) app.setPolicyId(policy.getId());
        LeaveApplication saved = applicationRepo.save(app);

        String summary = type.getName() + " leave from " + req.fromDate() + " to " + req.toDate();
        UUID approvalId = approvalClient.submitForApproval(req, summary, authHeader);
        if (approvalId != null) {
            saved.setApprovalRequestId(approvalId);
            saved.setWorkflowStatus("IN_APPROVAL");
            applicationRepo.save(saved);
        }
        return saved;
    }

    @Transactional
    public LeaveApplication approve(UUID id, UUID approverId, String comment) {
        LeaveApplication app = applicationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave application not found"));
        if (!"PENDING".equals(app.getStatus())) {
            throw new RuntimeException("Only pending applications can be approved");
        }
        app.setStatus("APPROVED");
        app.setApproverId(approverId);
        app.setApproverComment(comment);
        app.setApprovedAt(LocalDate.now());
        app.setWorkflowStatus("APPROVED");
        int year = app.getFromDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(app.getEmployeeId(), app.getLeaveTypeId(), year)
                .orElseThrow(() -> new RuntimeException("Leave balance not found"));
        double taken = app.getWorkingDays() != null ? app.getWorkingDays() : app.getNumberOfDays();
        balance.setAvailedBalance((balance.getAvailedBalance() == null ? BigDecimal.ZERO : balance.getAvailedBalance()).add(BigDecimal.valueOf(taken)));
        balanceRepo.save(balance);
        if (app.getApprovalRequestId() != null) {
            approvalClient.recordDecision(app.getApprovalRequestId(), "APPROVED", comment, null);
        }
        return applicationRepo.save(app);
    }

    @Transactional
    public LeaveApplication reject(UUID id, UUID approverId, String reason) {
        LeaveApplication app = applicationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave application not found"));
        if (!"PENDING".equals(app.getStatus())) {
            throw new RuntimeException("Only pending applications can be rejected");
        }
        app.setStatus("REJECTED");
        app.setApproverId(approverId);
        app.setApproverComment(reason);
        app.setWorkflowStatus("REJECTED");
        int year = app.getFromDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(app.getEmployeeId(), app.getLeaveTypeId(), year)
                .orElseThrow(() -> new RuntimeException("Leave balance not found"));
        double taken = app.getWorkingDays() != null ? app.getWorkingDays() : app.getNumberOfDays();
        balance.setAvailableBalance((balance.getAvailableBalance() == null ? BigDecimal.ZERO : balance.getAvailableBalance()).add(BigDecimal.valueOf(taken)));
        balanceRepo.save(balance);
        if (app.getApprovalRequestId() != null) {
            approvalClient.recordDecision(app.getApprovalRequestId(), "REJECTED", reason, null);
        }
        return applicationRepo.save(app);
    }

    @Transactional
    public LeaveApplication cancel(UUID id) {
        LeaveApplication app = applicationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave application not found"));
        if ("APPROVED".equals(app.getStatus()) || "PENDING".equals(app.getStatus())) {
            int year = app.getFromDate().getYear();
            LeaveBalance balance = balanceRepo
                    .findByEmployeeIdAndLeaveTypeIdAndYear(app.getEmployeeId(), app.getLeaveTypeId(), year)
                    .orElseThrow(() -> new RuntimeException("Leave balance not found"));
            double taken = app.getWorkingDays() != null ? app.getWorkingDays() : app.getNumberOfDays();
            balance.setAvailableBalance((balance.getAvailableBalance() == null ? BigDecimal.ZERO : balance.getAvailableBalance()).add(BigDecimal.valueOf(taken)));
            if ("APPROVED".equals(app.getStatus())) {
                balance.setAvailedBalance((balance.getAvailedBalance() == null ? BigDecimal.ZERO : balance.getAvailedBalance()).subtract(BigDecimal.valueOf(taken)));
            }
            balanceRepo.save(balance);
        }
        app.setStatus("CANCELLED");
        app.setWorkflowStatus("CANCELLED");
        return applicationRepo.save(app);
    }

    public List<LeaveApplication> findByEmployee(UUID employeeId) {
        return applicationRepo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<LeaveApplication> findByStatus(String status) {
        return applicationRepo.findByStatus(status);
    }

    public List<LeaveApplication> findPendingForApprover(UUID approverId) {
        return applicationRepo.findByApproverId(approverId);
    }

    public List<LeaveApplication> findInDateRange(LocalDate from, LocalDate to) {
        return applicationRepo.findAll().stream()
                .filter(a -> !a.getFromDate().isAfter(to) && !a.getToDate().isBefore(from))
                .toList();
    }

    /**
     * Trigger an on-demand accrual run for a single employee + type. Returns
     * the updated balance, or null if no policy applied.
     */
    public LeaveBalance triggerAccrual(UUID employeeId, UUID leaveTypeId,
                                       UUID departmentId, UUID companyId,
                                       Integer year, Integer month) {
        return accrualService.runAccrual(employeeId, leaveTypeId, departmentId, companyId, year, month);
    }
}
