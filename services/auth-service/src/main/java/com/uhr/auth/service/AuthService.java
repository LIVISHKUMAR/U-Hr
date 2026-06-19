package com.uhr.auth.service;

import com.uhr.auth.audit.AuditService;
import com.uhr.auth.entity.User;
import com.uhr.auth.exception.AccountLockedException;
import com.uhr.auth.exception.InvalidCredentialsException;
import com.uhr.auth.rbac.dto.UserRbacContext;
import com.uhr.auth.rbac.service.LoginAuditService;
import com.uhr.auth.rbac.service.RbacService;
import com.uhr.auth.repository.UserRepository;
import com.uhr.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RbacService rbacService;
    private final LoginAuditService loginAuditService;
    private final AuditService auditService;

    private static final int MAX_FAILED_ATTEMPTS = 5;

    @Transactional
    public Map<String, Object> login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            loginAuditService.recordFailure(null, username, "blank credentials");
            auditService.recordFailure("LOGIN_FAILURE", "auth", "User", null, "blank credentials");
            throw new InvalidCredentialsException("Username and password are required");
        }

        String normalized = username.trim().toLowerCase();
        Optional<User> opt = userRepository.findByUsername(normalized);
        if (opt.isEmpty()) {
            opt = userRepository.findByEmailIgnoreCase(normalized);
        }

        User user = opt.orElseGet(() -> {
            log.warn("Login failed: user not found [{}]", normalized);
            loginAuditService.recordFailure(null, normalized, "user not found");
            auditService.recordFailure("LOGIN_FAILURE", "auth", "User", null,
                    "user not found: " + normalized);
            throw new InvalidCredentialsException("Invalid username or password");
        });

        if (Boolean.TRUE.equals(user.getIsLocked())) {
            loginAuditService.recordFailure(user.getId(), user.getUsername(), "account locked");
            auditService.recordFailure("LOGIN_FAILURE", "auth", "User", user.getId(),
                    "account locked");
            throw new AccountLockedException("Account is locked. Please contact administrator.");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            loginAuditService.recordFailure(user.getId(), user.getUsername(), "account inactive");
            auditService.recordFailure("LOGIN_FAILURE", "auth", "User", user.getId(),
                    "account inactive");
            throw new AccountLockedException("Account is inactive. Please contact administrator.");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            int failed = (user.getFailedLoginAttempts() == null ? 0 : user.getFailedLoginAttempts()) + 1;
            user.setFailedLoginAttempts(failed);
            if (failed >= MAX_FAILED_ATTEMPTS) {
                user.setIsLocked(true);
                userRepository.save(user);
                log.warn("Account locked due to {} failed attempts: {}", failed, user.getUsername());
                loginAuditService.recordFailure(user.getId(), user.getUsername(),
                        "locked after " + failed + " attempts");
                auditService.recordFailure("LOGIN_FAILURE", "auth", "User", user.getId(),
                        "locked after " + failed + " attempts");
                throw new AccountLockedException("Account locked after too many failed attempts.");
            }
            userRepository.save(user);
            log.warn("Invalid password for user [{}], attempt {}/{}", user.getUsername(), failed, MAX_FAILED_ATTEMPTS);
            loginAuditService.recordFailure(user.getId(), user.getUsername(), "invalid password");
            auditService.recordFailure("LOGIN_FAILURE", "auth", "User", user.getId(),
                    "invalid password (attempt " + failed + ")");
            throw new InvalidCredentialsException("Invalid username or password");
        }

        user.setFailedLoginAttempts(0);
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        UserRbacContext ctx = rbacService.contextFor(user);
        String access = jwtService.generateAccessToken(user, ctx);
        String refresh = jwtService.generateRefreshToken(user);
        loginAuditService.recordSuccess(user.getId(), user.getUsername());
        auditService.recordSuccess("LOGIN_SUCCESS", "auth", "User", user.getId(),
                null, Map.of("username", user.getUsername()));
        log.info("User logged in successfully: {} (roles={}, perms={})",
                user.getUsername(),
                ctx.roles() != null ? ctx.roles().size() : 0,
                ctx.permissions() != null ? ctx.permissions().size() : 0);

        return jwtService.buildTokenResponse(user, access, refresh, ctx);
    }

    @Transactional
    public Map<String, Object> refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidCredentialsException("Refresh token is required");
        }
        try {
            Claims claims = jwtService.parse(refreshToken);
            String type = claims.get("type", String.class);
            if (!"refresh".equals(type)) {
                throw new InvalidCredentialsException("Invalid token type");
            }
            String userId = claims.getSubject();
            User user = userRepository.findById(java.util.UUID.fromString(userId))
                    .orElseThrow(() -> new InvalidCredentialsException("User not found"));
            if (Boolean.TRUE.equals(user.getIsLocked()) || !Boolean.TRUE.equals(user.getIsActive())) {
                throw new AccountLockedException("Account is not active");
            }
            UserRbacContext ctx = rbacService.contextFor(user);
            String access = jwtService.generateAccessToken(user, ctx);
            String newRefresh = jwtService.generateRefreshToken(user);
            return jwtService.buildTokenResponse(user, access, newRefresh, ctx);
        } catch (JwtException ex) {
            log.warn("Refresh token invalid: {}", ex.getMessage());
            throw new InvalidCredentialsException("Invalid or expired refresh token");
        }
    }

    @Transactional
    public void save(User user) {
        userRepository.save(user);
    }
}
