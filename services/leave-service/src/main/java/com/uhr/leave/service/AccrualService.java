package com.uhr.leave.service;

import com.uhr.leave.entity.*;
import com.uhr.leave.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Phase 1.4 accrual engine. Manual triggers expose the same logic that
 * the scheduled job (when {@code feature.leave.accrual} is ON) will run
 * once per month.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccrualService {

    private final LeavePolicyRepository policyRepo;
    private final LeavePolicyAssignmentRepository assignmentRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveAccrualLedgerRepository ledgerRepo;

    /**
     * Run accrual for one employee + leave type for the given period.
     * Returns the new balance, or null if no policy applied.
     */
    @Transactional
    public LeaveBalance runAccrual(UUID employeeId, UUID leaveTypeId,
                                   UUID departmentId, UUID companyId,
                                   Integer year, Integer month) {
        LeavePolicy policy = findPolicy(employeeId, departmentId, companyId, leaveTypeId);
        if (policy == null || Boolean.FALSE.equals(policy.getIsActive())) {
            return null;
        }
        BigDecimal days = computeAccrualDays(policy, year, month);
        if (days == null || days.signum() == 0) {
            return null;
        }

        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(employeeId, leaveTypeId, year)
                .orElseGet(() -> {
                    LeaveBalance b = new LeaveBalance();
                    b.setEmployeeId(employeeId);
                    b.setLeaveTypeId(leaveTypeId);
                    b.setYear(year);
                    b.setOpeningBalance(BigDecimal.ZERO);
                    b.setAccruedBalance(BigDecimal.ZERO);
                    b.setAvailedBalance(BigDecimal.ZERO);
                    b.setAvailableBalance(BigDecimal.ZERO);
                    b.setCarryForwarded(BigDecimal.ZERO);
                    b.setEncashed(BigDecimal.ZERO);
                    return b;
                });

        balance.setPolicyId(policy.getId());
        balance.setLastAccrualDate(LocalDate.now());
        BigDecimal currentAccrued = balance.getAccruedBalance() == null
                ? BigDecimal.ZERO : balance.getAccruedBalance();
        BigDecimal currentAvailed = balance.getAvailedBalance() == null
                ? BigDecimal.ZERO : balance.getAvailedBalance();
        BigDecimal newAccrued = currentAccrued.add(days);
        BigDecimal newAvailable = newAccrued.subtract(currentAvailed);
        balance.setAccruedBalance(newAccrued);
        balance.setAvailableBalance(newAvailable);
        balanceRepo.save(balance);

        LeaveAccrualLedger entry = new LeaveAccrualLedger();
        entry.setEmployeeId(employeeId);
        entry.setLeaveTypeId(leaveTypeId);
        entry.setPolicyId(policy.getId());
        entry.setPeriodYear(year);
        entry.setPeriodMonth(month);
        entry.setAccrualType(determineType(policy, month));
        entry.setDays(days);
        entry.setBalanceAfter(newAvailable);
        entry.setReference("accrual-job");
        entry.setNotes("Phase 1.4 monthly accrual");
        ledgerRepo.save(entry);

        log.info("Accrual run: emp={} type={} days={} newAvail={}",
                employeeId, leaveTypeId, days, newAvailable);
        return balance;
    }

    private BigDecimal computeAccrualDays(LeavePolicy policy, Integer year, Integer month) {
        String method = policy.getAccrualMethod() == null ? "YEARLY" : policy.getAccrualMethod().toUpperCase();
        BigDecimal annual = policy.getAnnualEntitlement() == null
                ? BigDecimal.ZERO : policy.getAnnualEntitlement();
        switch (method) {
            case "YEARLY":
                if (month != null && month == 1) {
                    return annual;
                }
                return BigDecimal.ZERO;
            case "MONTHLY":
                if (month == null) return BigDecimal.ZERO;
                return annual.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
            case "QUARTERLY":
                if (month == null) return BigDecimal.ZERO;
                if (month == 1 || month == 4 || month == 7 || month == 10) {
                    return annual.divide(BigDecimal.valueOf(4), 4, RoundingMode.HALF_UP);
                }
                return BigDecimal.ZERO;
            case "FIXED":
                return policy.getAccrualAmount() == null ? BigDecimal.ZERO : policy.getAccrualAmount();
            default:
                return BigDecimal.ZERO;
        }
    }

    private String determineType(LeavePolicy policy, Integer month) {
        if (month == null) return "INITIAL";
        String m = policy.getAccrualMethod() == null ? "YEARLY" : policy.getAccrualMethod().toUpperCase();
        return switch (m) {
            case "MONTHLY" -> "MONTHLY";
            case "QUARTERLY" -> "QUARTERLY";
            case "YEARLY" -> "YEARLY";
            default -> "ADJUSTMENT";
        };
    }

    public List<LeaveAccrualLedger> findByEmployee(UUID employeeId) {
        return ledgerRepo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    private LeavePolicy findPolicy(UUID employeeId, UUID departmentId, UUID companyId, UUID leaveTypeId) {
        List<LeavePolicyAssignment> assignments = assignmentRepo.findApplicableFor(
                employeeId, departmentId, companyId, LocalDate.now());
        for (LeavePolicyAssignment a : assignments) {
            LeavePolicy p = policyRepo.findById(a.getPolicyId()).orElse(null);
            if (p != null && Boolean.TRUE.equals(p.getIsActive())
                    && p.getLeaveTypeId().equals(leaveTypeId)) {
                return p;
            }
        }
        return policyRepo.findByLeaveTypeId(leaveTypeId).stream()
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .filter(p -> p.getCompanyId() == null || p.getCompanyId().equals(companyId))
                .findFirst().orElse(null);
    }
}
