package com.uhr.leave.service;
import com.uhr.leave.entity.LeaveApplication;
import com.uhr.leave.entity.LeaveBalance;
import com.uhr.leave.entity.LeaveType;
import com.uhr.leave.repository.LeaveApplicationRepository;
import com.uhr.leave.repository.LeaveBalanceRepository;
import com.uhr.leave.repository.LeaveTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class LeaveService {
    private final LeaveTypeRepository leaveTypeRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveApplicationRepository applicationRepo;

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

    @Transactional
    public LeaveApplication apply(LeaveApplication app) {
        app.setStatus("PENDING");
        LeaveType type = findLeaveTypeById(app.getLeaveTypeId());
        int year = app.getFromDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(app.getEmployeeId(), app.getLeaveTypeId(), year)
                .orElseThrow(() -> new RuntimeException("No leave balance found for this type and year"));
        if (balance.getAvailableBalance() < app.getNumberOfDays()) {
            throw new RuntimeException("Insufficient leave balance");
        }
        balance.setAvailableBalance(balance.getAvailableBalance() - app.getNumberOfDays());
        balanceRepo.save(balance);
        return applicationRepo.save(app);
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
        int year = app.getFromDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(app.getEmployeeId(), app.getLeaveTypeId(), year)
                .orElseThrow(() -> new RuntimeException("Leave balance not found"));
        balance.setAvailedBalance(balance.getAvailedBalance() + app.getNumberOfDays());
        balanceRepo.save(balance);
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
        int year = app.getFromDate().getYear();
        LeaveBalance balance = balanceRepo
                .findByEmployeeIdAndLeaveTypeIdAndYear(app.getEmployeeId(), app.getLeaveTypeId(), year)
                .orElseThrow(() -> new RuntimeException("Leave balance not found"));
        balance.setAvailableBalance(balance.getAvailableBalance() + app.getNumberOfDays());
        balanceRepo.save(balance);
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
            balance.setAvailableBalance(balance.getAvailableBalance() + app.getNumberOfDays());
            if ("APPROVED".equals(app.getStatus())) {
                balance.setAvailedBalance(balance.getAvailedBalance() - app.getNumberOfDays());
            }
            balanceRepo.save(balance);
        }
        app.setStatus("CANCELLED");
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
}
