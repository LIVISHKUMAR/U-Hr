package com.uhr.leave.dto;

import java.time.LocalDate;
import java.util.UUID;

public record LeaveBalanceSummary(
        UUID leaveTypeId,
        String leaveTypeCode,
        String leaveTypeName,
        Integer year,
        Double opening,
        Double accrued,
        Double taken,
        Double pending,
        Double available,
        Double carryForwarded,
        LocalDate lastAccrualDate
) {}
