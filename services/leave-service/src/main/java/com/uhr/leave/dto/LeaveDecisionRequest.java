package com.uhr.leave.dto;

public record LeaveDecisionRequest(
        String comment,
        Boolean override
) {}
