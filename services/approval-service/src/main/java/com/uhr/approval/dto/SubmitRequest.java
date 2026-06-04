package com.uhr.approval.dto;

import java.util.UUID;

public record SubmitRequest(
    String workflowKey,
    String entityType,
    UUID entityId,
    String summary,
    String payload,
    String priority
) {}
