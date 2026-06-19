package com.uhr.auth.rbac.service;

import com.uhr.auth.rbac.entity.LoginAttempt;
import com.uhr.auth.rbac.repository.LoginAttemptRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

/**
 * Records login attempts to the {@code login_attempts} table. Gated by
 * {@code feature.login_audit} (default on). Always uses a fresh transaction
 * so failures here do not roll back the surrounding login flow.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAuditService {

    private final LoginAttemptRepository repository;
    private final FeatureFlagService featureFlagService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSuccess(UUID userId, String username) {
        if (!featureFlagService.isEnabled(FeatureFlagService.LOGIN_AUDIT)) return;
        try {
            repository.save(buildAttempt(userId, username, true, null));
        } catch (Exception e) {
            log.warn("Failed to record successful login attempt for {}: {}", username, e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(UUID userId, String username, String reason) {
        if (!featureFlagService.isEnabled(FeatureFlagService.LOGIN_AUDIT)) return;
        try {
            repository.save(buildAttempt(userId, username, false, reason));
        } catch (Exception e) {
            log.warn("Failed to record failed login attempt for {}: {}", username, e.getMessage());
        }
    }

    private LoginAttempt buildAttempt(UUID userId, String username, boolean success, String reason) {
        HttpServletRequest req = currentRequest();
        String ip = req != null ? extractIp(req) : null;
        String ua = req != null ? truncate(req.getHeader("User-Agent"), 500) : null;
        return LoginAttempt.builder()
                .userId(userId)
                .username(truncate(username, 255))
                .ipAddress(truncate(ip, 64))
                .userAgent(ua)
                .success(success)
                .failureReason(truncate(reason, 255))
                .build();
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
}
