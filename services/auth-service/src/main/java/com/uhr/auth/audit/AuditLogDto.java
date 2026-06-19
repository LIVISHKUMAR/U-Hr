package com.uhr.auth.audit;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Row representation of {@code audit_logs} returned by GET /api/v1/audit-logs. */
public record AuditLogDto(
        UUID id,
        UUID userId,
        String actorUsername,
        String actorRole,
        UUID companyId,
        String action,
        String module,
        String entityType,
        UUID entityId,
        String outcome,
        String httpMethod,
        String path,
        String requestId,
        String correlationId,
        Long durationMs,
        String ipAddress,
        String userAgent,
        String errorMessage,
        Instant createdAt
) {
    public static AuditLogDto from(AuditLog a) {
        return new AuditLogDto(
                a.getId(), a.getUserId(), a.getActorUsername(), a.getActorRole(), a.getCompanyId(),
                a.getAction(), a.getModule(), a.getEntityType(), a.getEntityId(), a.getOutcome(),
                a.getHttpMethod(), a.getPath(), a.getRequestId(), a.getCorrelationId(),
                a.getDurationMs(), a.getIpAddress(), a.getUserAgent(), a.getErrorMessage(),
                a.getCreatedAt());
    }
}
