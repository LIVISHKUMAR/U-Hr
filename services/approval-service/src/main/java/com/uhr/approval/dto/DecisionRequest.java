package com.uhr.approval.dto;

public record DecisionRequest(
    String approverId,
    String approverName,
    String decision,
    String comments
) {}
