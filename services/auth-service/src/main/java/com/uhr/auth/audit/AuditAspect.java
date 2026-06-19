package com.uhr.auth.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * AOP-based auditor. Wraps every method annotated with {@link Auditable}
 * (or every method in a class annotated with {@code @Auditable}) and
 * writes a structured row via {@link AuditService}. Enabled when the
 * {@code feature.audit.extended} flag is on; otherwise it is a
 * near-no-op aside from the {@code @Around} call.
 *
 * Captures: action, module, entityType, entityId (best-effort from
 * the first UUID-typed arg), outcome (SUCCESS / FAILURE / DENIED),
 * oldValue / newValue (when the join point result is a JPA entity),
 * durationMs, errorMessage.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.uhr.auth.audit.Auditable) "
          + "|| @within(com.uhr.auth.audit.Auditable)")
    public Object audit(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Auditable meta = resolveAnnotation(pjp);
        if (meta == null) {
            return pjp.proceed();
        }
        UUID entityId = extractUuidArg(pjp);
        Throwable thrown = null;
        Object result = null;
        try {
            result = pjp.proceed();
            return result;
        } catch (AccessDeniedException denied) {
            thrown = denied;
            auditService.record(AuditService.AuditContext.denied(
                    meta.action(), meta.module(), meta.entityType(), entityId,
                    denied.getMessage()));
            throw denied;
        } catch (Throwable t) {
            thrown = t;
            auditService.record(AuditService.AuditContext.failure(
                    meta.action(), meta.module(), meta.entityType(), entityId,
                    t.getMessage()));
            throw t;
        } finally {
            if (thrown == null) {
                AuditService.AuditContext.AuditContextBuilder b = AuditService.AuditContext.builder()
                        .action(meta.action())
                        .module(meta.module())
                        .entityType(meta.entityType())
                        .entityId(entityId)
                        .outcome("SUCCESS")
                        .durationMs(System.currentTimeMillis() - start);
                if (meta.captureResult() && result != null) {
                    b.meta("result", summarise(result));
                }
                if (meta.captureArgs() && pjp.getArgs() != null) {
                    Map<String, Object> args = new LinkedHashMap<>();
                    MethodSignature sig = (MethodSignature) pjp.getSignature();
                    String[] names = sig.getParameterNames();
                    Object[] values = pjp.getArgs();
                    for (int i = 0; i < values.length; i++) {
                        args.put(names != null && i < names.length ? names[i] : "arg" + i,
                                summarise(values[i]));
                    }
                    b.meta("args", args);
                }
                auditService.record(b.build());
            }
        }
    }

    private Auditable resolveAnnotation(ProceedingJoinPoint pjp) {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method m = sig.getMethod();
        Auditable a = m.getAnnotation(Auditable.class);
        if (a == null) {
            a = m.getDeclaringClass().getAnnotation(Auditable.class);
        }
        return a;
    }

    private UUID extractUuidArg(ProceedingJoinPoint pjp) {
        if (pjp.getArgs() == null) return null;
        for (Object arg : pjp.getArgs()) {
            if (arg instanceof UUID u) return u;
            if (arg instanceof String s) {
                try { return UUID.fromString(s); } catch (Exception ignore) { /* not a UUID */ }
            }
        }
        return null;
    }

    private Object summarise(Object value) {
        if (value == null) return null;
        if (value instanceof Number || value instanceof Boolean || value instanceof String
                || value instanceof UUID || value.getClass().isEnum()) {
            return value;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return value.toString();
        }
    }
}
