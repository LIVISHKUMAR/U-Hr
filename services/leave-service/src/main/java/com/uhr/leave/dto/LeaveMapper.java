package com.uhr.leave.dto;

import com.uhr.leave.entity.LeaveApplication;
import com.uhr.leave.entity.LeaveBalance;

import java.time.LocalDate;
import java.util.UUID;

public final class LeaveMapper {

    private LeaveMapper() {}

    public static LeaveApplication toEntity(LeaveApplicationRequest req) {
        LeaveApplication a = new LeaveApplication();
        a.setEmployeeId(req.employeeId());
        a.setLeaveTypeId(req.leaveTypeId());
        a.setFromDate(req.fromDate());
        a.setToDate(req.toDate());
        a.setReason(req.reason());
        a.setContactDuringLeave(req.contactDuringLeave());
        a.setDocumentUrl(req.documentUrl());
        a.setStatus("PENDING");
        a.setWorkflowStatus("SUBMITTED");
        if (req.policyId() != null) a.setPolicyId(req.policyId());
        return a;
    }

    public static LeaveBalanceSummary toSummary(LeaveBalance b, String code, String name) {
        return new LeaveBalanceSummary(
                b.getLeaveTypeId(),
                code,
                name,
                b.getYear(),
                b.getOpeningBalance() == null ? 0.0 : b.getOpeningBalance().doubleValue(),
                b.getAccruedBalance() == null ? 0.0 : b.getAccruedBalance().doubleValue(),
                b.getAvailedBalance() == null ? 0.0 : b.getAvailedBalance().doubleValue(),
                b.getAvailedBalance() == null ? 0.0 : b.getAvailedBalance().doubleValue(),
                b.getAvailableBalance() == null ? 0.0 : b.getAvailableBalance().doubleValue(),
                b.getCarryForwarded() == null ? 0.0 : b.getCarryForwarded().doubleValue(),
                b.getLastAccrualDate()
        );
    }
}
