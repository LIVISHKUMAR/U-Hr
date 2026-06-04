package com.uhr.notification.config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
public class AuditAspect {

    @Around("execution(* com.uhr.notification.controller.*.*(..))")
    public Object audit(ProceedingJoinPoint jp) throws Throwable {
        long start = System.currentTimeMillis();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = auth != null && auth.isAuthenticated() ? auth.getName() : "SYSTEM";
        String httpMethod = "";
        String path = "";
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            httpMethod = attrs.getRequest().getMethod();
            path = attrs.getRequest().getRequestURI();
        }
        try {
            Object result = jp.proceed();
            log.info("AUDIT|{}|{}|{}|{}|{}ms|SUCCESS", user, httpMethod, path,
                    jp.getTarget().getClass().getSimpleName() + "." + jp.getSignature().getName(),
                    System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            log.warn("AUDIT|{}|{}|{}|{}|ERROR={}", user, httpMethod, path,
                    jp.getTarget().getClass().getSimpleName() + "." + jp.getSignature().getName(),
                    e.getMessage());
            throw e;
        }
    }
}
