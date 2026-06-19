package com.uhr.auth.audit;

import com.uhr.auth.rbac.service.FeatureFlagService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Writes structured rows to {@code audit_logs}. The {@code feature.audit.extended}
 * flag toggles the whole pipeline. The {@code LoginAuditService} (login_attempts)
 * remains independently controlled by {@code feature.login_audit}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;
    private final FeatureFlagService featureFlagService;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AuditContext ctx) {
        if (!featureFlagService.isEnabled(FeatureFlagService.AUDIT_EXTENDED)) return;
        if (ctx == null) return;
        try {
            AuditLog row = new AuditLog();
            applyContext(row, ctx);
            repository.save(row);
        } catch (Exception e) {
            log.warn("Failed to write audit log: {}", e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSuccess(String action, String module, String entityType, UUID entityId,
                              Object oldValue, Object newValue) {
        record(AuditContext.success(action, module, entityType, entityId, oldValue, newValue));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(String action, String module, String entityType, UUID entityId,
                              String errorMessage) {
        record(AuditContext.failure(action, module, entityType, entityId, errorMessage));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordDenied(String action, String module, String entityType, UUID entityId,
                             String reason) {
        record(AuditContext.denied(action, module, entityType, entityId, reason));
    }

    public AuditContext.AuditContextBuilder contextBuilder() {
        return AuditContext.builder().captureRequest(true);
    }

    private void applyContext(AuditLog row, AuditContext ctx) {
        row.setAction(ctx.action());
        row.setModule(ctx.module());
        row.setEntityType(ctx.entityType());
        row.setEntityId(ctx.entityId());
        row.setOutcome(ctx.outcome() != null ? ctx.outcome() : "SUCCESS");
        row.setOldValues(toJson(ctx.oldValue()));
        row.setNewValues(toJson(ctx.newValue()));
        row.setChangedFields(toJson(ctx.changedFields()));
        row.setMetadata(toJson(ctx.metadata()));
        row.setErrorMessage(ctx.errorMessage());

        HttpServletRequest req = currentRequest();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            row.setActorUsername(auth.getName());
            row.setActorRole(primaryRole(auth));
            try {
                row.setUserId(UUID.fromString(String.valueOf(auth.getPrincipal())));
            } catch (Exception ignore) { /* principal not a UUID */ }
        }
        if (req != null) {
            row.setIpAddress(extractIp(req));
            row.setUserAgent(truncate(req.getHeader("User-Agent"), 500));
            row.setHttpMethod(req.getMethod());
            row.setPath(truncate(req.getRequestURI(), 500));
            row.setRequestId(req.getHeader("X-Request-Id"));
            row.setCorrelationId(req.getHeader("X-Correlation-Id"));
        }
        if (ctx.durationMs() != null) row.setDurationMs(ctx.durationMs());
    }

    private String primaryRole(Authentication auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .findFirst()
                .map(a -> a.substring(5))
                .orElse(null);
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }

    private String extractIp(HttpServletRequest req) {
        String h = req.getHeader("X-Forwarded-For");
        if (h != null && !h.isBlank()) return h.split(",")[0].trim();
        h = req.getHeader("X-Real-IP");
        if (h != null && !h.isBlank()) return h;
        return req.getRemoteAddr();
    }

    private String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }

    private String toJson(Object value) {
        if (value == null) return null;
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    // ---- Fluent builder ----

    public static final class AuditContext {
        private final String action;
        private final String module;
        private final String entityType;
        private final UUID entityId;
        private final String outcome;
        private final Object oldValue;
        private final Object newValue;
        private final Map<String, Object> changedFields;
        private final Map<String, Object> metadata;
        private final String errorMessage;
        private final Long durationMs;
        private final boolean captureRequest;

        private AuditContext(AuditContextBuilder b) {
            this.action = b.action;
            this.module = b.module;
            this.entityType = b.entityType;
            this.entityId = b.entityId;
            this.outcome = b.outcome;
            this.oldValue = b.oldValue;
            this.newValue = b.newValue;
            this.changedFields = b.changedFields;
            this.metadata = b.metadata;
            this.errorMessage = b.errorMessage;
            this.durationMs = b.durationMs;
            this.captureRequest = b.captureRequest;
        }

        public static AuditContextBuilder builder() { return new AuditContextBuilder(); }

        public static AuditContext success(String action, String module, String entityType,
                                           UUID entityId, Object oldValue, Object newValue) {
            return builder().action(action).module(module).entityType(entityType)
                    .entityId(entityId).outcome("SUCCESS")
                    .oldValue(oldValue).newValue(newValue).build();
        }

        public static AuditContext failure(String action, String module, String entityType,
                                           UUID entityId, String errorMessage) {
            return builder().action(action).module(module).entityType(entityType)
                    .entityId(entityId).outcome("FAILURE").errorMessage(errorMessage).build();
        }

        public static AuditContext denied(String action, String module, String entityType,
                                          UUID entityId, String reason) {
            return builder().action(action).module(module).entityType(entityType)
                    .entityId(entityId).outcome("DENIED").errorMessage(reason).build();
        }

        public String action() { return action; }
        public String module() { return module; }
        public String entityType() { return entityType; }
        public UUID entityId() { return entityId; }
        public String outcome() { return outcome; }
        public Object oldValue() { return oldValue; }
        public Object newValue() { return newValue; }
        public Map<String, Object> changedFields() { return changedFields; }
        public Map<String, Object> metadata() { return metadata; }
        public String errorMessage() { return errorMessage; }
        public Long durationMs() { return durationMs; }
        public boolean captureRequest() { return captureRequest; }

        public static final class AuditContextBuilder {
            private String action;
            private String module;
            private String entityType;
            private UUID entityId;
            private String outcome;
            private Object oldValue;
            private Object newValue;
            private Map<String, Object> changedFields;
            private Map<String, Object> metadata;
            private String errorMessage;
            private Long durationMs;
            private boolean captureRequest;

            public AuditContextBuilder action(String v) { this.action = v; return this; }
            public AuditContextBuilder module(String v) { this.module = v; return this; }
            public AuditContextBuilder entityType(String v) { this.entityType = v; return this; }
            public AuditContextBuilder entityId(UUID v) { this.entityId = v; return this; }
            public AuditContextBuilder outcome(String v) { this.outcome = v; return this; }
            public AuditContextBuilder oldValue(Object v) { this.oldValue = v; return this; }
            public AuditContextBuilder newValue(Object v) { this.newValue = v; return this; }
            public AuditContextBuilder changedFields(Map<String, Object> v) { this.changedFields = v; return this; }
            public AuditContextBuilder metadata(Map<String, Object> v) { this.metadata = v; return this; }
            public AuditContextBuilder errorMessage(String v) { this.errorMessage = v; return this; }
            public AuditContextBuilder durationMs(Long v) { this.durationMs = v; return this; }
            public AuditContextBuilder captureRequest(boolean v) { this.captureRequest = v; return this; }
            public AuditContextBuilder meta(String key, Object value) {
                if (this.metadata == null) this.metadata = new LinkedHashMap<>();
                this.metadata.put(key, value);
                return this;
            }
            public AuditContext build() { return new AuditContext(this); }
        }
    }
}
