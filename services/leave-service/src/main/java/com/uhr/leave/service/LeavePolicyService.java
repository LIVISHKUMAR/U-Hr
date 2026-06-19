package com.uhr.leave.service;

import com.uhr.leave.dto.LeavePolicyEvaluationResult;
import com.uhr.leave.entity.LeavePolicy;
import com.uhr.leave.entity.LeavePolicyAssignment;
import com.uhr.leave.repository.LeavePolicyAssignmentRepository;
import com.uhr.leave.repository.LeavePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeavePolicyService {

    private final LeavePolicyRepository policyRepo;
    private final LeavePolicyAssignmentRepository assignmentRepo;
    private final HolidayService holidayService;

    public List<LeavePolicy> findAll() { return policyRepo.findAll(); }
    public List<LeavePolicy> findByCompany(UUID companyId) { return policyRepo.findByCompanyId(companyId); }
    public List<LeavePolicy> findByLeaveType(UUID leaveTypeId) { return policyRepo.findByLeaveTypeId(leaveTypeId); }

    public LeavePolicy findById(UUID id) {
        return policyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave policy not found: " + id));
    }

    @Transactional
    public LeavePolicy create(LeavePolicy policy) { return policyRepo.save(policy); }

    @Transactional
    public LeavePolicy update(UUID id, LeavePolicy updated) {
        LeavePolicy existing = findById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setAnnualEntitlement(updated.getAnnualEntitlement());
        existing.setAccrualMethod(updated.getAccrualMethod());
        existing.setAccrualFrequency(updated.getAccrualFrequency());
        existing.setAccrualAmount(updated.getAccrualAmount());
        existing.setProrateOnJoining(updated.getProrateOnJoining());
        existing.setCarryForwardAllowed(updated.getCarryForwardAllowed());
        existing.setMaxCarryForwardDays(updated.getMaxCarryForwardDays());
        existing.setCarryForwardExpiryMonths(updated.getCarryForwardExpiryMonths());
        existing.setEncashmentAllowed(updated.getEncashmentAllowed());
        existing.setMaxEncashmentDays(updated.getMaxEncashmentDays());
        existing.setMinDaysPerRequest(updated.getMinDaysPerRequest());
        existing.setMaxDaysPerRequest(updated.getMaxDaysPerRequest());
        existing.setMaxConsecutiveDays(updated.getMaxConsecutiveDays());
        existing.setAdvanceNoticeDays(updated.getAdvanceNoticeDays());
        existing.setRequiresDocument(updated.getRequiresDocument());
        existing.setDocumentRequiredAfterDays(updated.getDocumentRequiredAfterDays());
        existing.setApplicableGender(updated.getApplicableGender());
        existing.setApplicableEmploymentTypes(updated.getApplicableEmploymentTypes());
        existing.setApplicableAfterProbation(updated.getApplicableAfterProbation());
        existing.setIsActive(updated.getIsActive());
        existing.setEffectiveFrom(updated.getEffectiveFrom());
        existing.setEffectiveTo(updated.getEffectiveTo());
        return policyRepo.save(existing);
    }

    @Transactional
    public void delete(UUID id) { policyRepo.deleteById(id); }

    @Transactional
    public LeavePolicyAssignment assign(LeavePolicyAssignment assignment) {
        return assignmentRepo.save(assignment);
    }

    @Transactional
    public void unassign(UUID assignmentId) { assignmentRepo.deleteById(assignmentId); }

    public List<LeavePolicyAssignment> listAssignments(UUID policyId) {
        return assignmentRepo.findActiveForPolicy(policyId, LocalDate.now());
    }

    public List<LeavePolicyAssignment> findAssignmentsForEmployee(UUID employeeId) {
        return assignmentRepo.findApplicableFor(employeeId, null, null, LocalDate.now());
    }

    /**
     * Find the highest-priority policy for a given employee + leave type,
     * considering company / department / employee level assignments.
     * Returns null if none.
     */
    public LeavePolicy resolvePolicy(UUID employeeId, UUID departmentId, UUID companyId, UUID leaveTypeId) {
        List<LeavePolicyAssignment> assignments = assignmentRepo.findApplicableFor(
                employeeId, departmentId, companyId, LocalDate.now());
        for (LeavePolicyAssignment a : assignments) {
            if (Boolean.FALSE.equals(a.getPolicyId() == null ? Boolean.TRUE : Boolean.TRUE)) continue;
            LeavePolicy p = policyRepo.findById(a.getPolicyId()).orElse(null);
            if (p != null && Boolean.TRUE.equals(p.getIsActive())
                    && p.getLeaveTypeId().equals(leaveTypeId)) {
                return p;
            }
        }
        // Fallback: any active policy for the leave type scoped to company or no-scope
        List<LeavePolicy> all = policyRepo.findByLeaveTypeId(leaveTypeId);
        return all.stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .filter(p -> p.getCompanyId() == null || p.getCompanyId().equals(companyId))
                .findFirst().orElse(null);
    }

    /**
     * Evaluate a leave request against its policy. Returns a result with
     * the working / holiday / total day breakdown and a boolean indicating
     * whether the request passes the policy rules.
     */
    public LeavePolicyEvaluationResult evaluate(LeavePolicy policy,
                                                UUID calendarId,
                                                LocalDate from,
                                                LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            return new LeavePolicyEvaluationResult(false, "Invalid date range",
                    0.0, 0.0, 0.0,
                    policy == null ? null : policy.getId(),
                    policy == null ? null : policy.getName(),
                    policy != null && Boolean.TRUE.equals(policy.getRequiresDocument()));
        }
        double working = holidayService.workingDays(calendarId, from, to);
        double total = (to.toEpochDay() - from.toEpochDay() + 1);
        double holidayDays = total - working;

        if (policy == null) {
            return new LeavePolicyEvaluationResult(true, "No policy bound; default allow",
                    working, holidayDays, total, null, null, false);
        }

        if (policy.getMinDaysPerRequest() != null && total < policy.getMinDaysPerRequest().doubleValue()) {
            return new LeavePolicyEvaluationResult(false,
                    "Below minimum days per request (" + policy.getMinDaysPerRequest() + ")",
                    working, holidayDays, total, policy.getId(), policy.getName(),
                    Boolean.TRUE.equals(policy.getRequiresDocument()));
        }
        if (policy.getMaxDaysPerRequest() != null && total > policy.getMaxDaysPerRequest().doubleValue()) {
            return new LeavePolicyEvaluationResult(false,
                    "Exceeds maximum days per request (" + policy.getMaxDaysPerRequest() + ")",
                    working, holidayDays, total, policy.getId(), policy.getName(),
                    Boolean.TRUE.equals(policy.getRequiresDocument()));
        }
        if (policy.getMaxConsecutiveDays() != null && total > policy.getMaxConsecutiveDays().doubleValue()) {
            return new LeavePolicyEvaluationResult(false,
                    "Exceeds maximum consecutive days (" + policy.getMaxConsecutiveDays() + ")",
                    working, holidayDays, total, policy.getId(), policy.getName(),
                    Boolean.TRUE.equals(policy.getRequiresDocument()));
        }
        if (policy.getAdvanceNoticeDays() != null) {
            long daysAhead = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), from);
            if (daysAhead < policy.getAdvanceNoticeDays()) {
                return new LeavePolicyEvaluationResult(false,
                        "Requires " + policy.getAdvanceNoticeDays() + " days advance notice",
                        working, holidayDays, total, policy.getId(), policy.getName(),
                        Boolean.TRUE.equals(policy.getRequiresDocument()));
            }
        }
        boolean requiresDoc = Boolean.TRUE.equals(policy.getRequiresDocument());
        if (policy.getDocumentRequiredAfterDays() != null
                && total >= policy.getDocumentRequiredAfterDays().doubleValue()) {
            requiresDoc = true;
        }
        return new LeavePolicyEvaluationResult(true, "OK",
                working, holidayDays, total, policy.getId(), policy.getName(), requiresDoc);
    }
}
