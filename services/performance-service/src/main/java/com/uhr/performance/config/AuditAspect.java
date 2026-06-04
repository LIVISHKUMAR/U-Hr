package com.uhr.performance.config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class AuditAspect {

    @Around("execution(* com.uhr.performance.controller.*.*(..))")
    public Object auditControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
                ? auth.getName() : "SYSTEM";

        HttpServletRequest request = null;
        String httpMethod = "";
        String path = "";
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            request = attrs.getRequest();
            httpMethod = request.getMethod();
            path = request.getRequestURI();
        }

        Object result;
        try {
            result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("AUDIT|{}|{}|{}|{}|{}ms|SUCCESS|args={}",
                    user, httpMethod, path, className + "." + methodName, elapsed,
                    isWriteOperation(httpMethod) ? Arrays.toString(joinPoint.getArgs()) : "N/A");
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            log.warn("AUDIT|{}|{}|{}|{}|{}ms|ERROR={}|args={}",
                    user, httpMethod, path, className + "." + methodName, elapsed,
                    e.getMessage(), isWriteOperation(httpMethod) ? Arrays.toString(joinPoint.getArgs()) : "N/A");
            throw e;
        }
        return result;
    }

    private boolean isWriteOperation(String method) {
        return "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method) || "DELETE".equals(method);
    }
}
