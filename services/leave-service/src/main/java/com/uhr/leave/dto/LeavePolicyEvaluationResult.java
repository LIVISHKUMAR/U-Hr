package com.uhr.leave.dto;

import java.time.LocalDate;
import java.util.UUID;

public record LeavePolicyEvaluationResult(
        boolean allowed,
        String reason,
        Double workingDays,
        Double holidayDays,
        Double totalDays,
        UUID policyId,
        String policyName,
        Boolean requiresDocument
) {}
