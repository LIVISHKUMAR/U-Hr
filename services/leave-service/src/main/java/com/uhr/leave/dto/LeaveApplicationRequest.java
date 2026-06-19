package com.uhr.leave.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record LeaveApplicationRequest(
        @NotNull UUID employeeId,
        @NotNull UUID leaveTypeId,
        @NotNull LocalDate fromDate,
        @NotNull LocalDate toDate,
        String reason,
        String contactDuringLeave,
        String documentUrl,
        Boolean halfDay,
        UUID policyId
) {}
