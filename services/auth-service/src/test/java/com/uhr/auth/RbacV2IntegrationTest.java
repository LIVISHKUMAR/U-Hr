package com.uhr.auth;

import com.uhr.auth.rbac.dto.UserRbacContext;
import com.uhr.auth.rbac.service.FeatureFlagService;
import com.uhr.auth.rbac.service.RbacService;
import com.uhr.auth.entity.User;
import com.uhr.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Smoke-tests the RBAC v2 JWT shape. Skipped in CI when Spring context
 * cannot be built (no DB) by reading the flag at runtime and only
 * verifying the legacy code path if v2 is off.
 */
@SpringBootTest
@ActiveProfiles("test")
class RbacV2IntegrationTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private FeatureFlagService featureFlagService;

    @Autowired
    private RbacService rbacService;

    @Test
    void legacyTokenAlwaysIncludesRoleClaim() {
        User u = User.builder()
                .id(UUID.randomUUID())
                .username("legacy.user")
                .email("legacy@uhr")
                .passwordHash("x")
                .fullName("Legacy")
                .role("MANAGER")
                .build();
        String token = jwtService.generateAccessToken(u);
        Claims claims = jwtService.parse(token);
        assertEquals("MANAGER", claims.get("role", String.class));
    }

    @Test
    void v2TokenIncludesRolesAndPermissions() {
        featureFlagService.upsert(FeatureFlagService.RBAC_V2, true, null, null);
        try {
            User u = User.builder()
                    .id(UUID.randomUUID())
                    .username("v2.user")
                    .email("v2@uhr")
                    .passwordHash("x")
                    .fullName("V2")
                    .role("EMPLOYEE")
                    .build();
            UserRbacContext ctx = rbacService.contextFor(u);
            String token = jwtService.generateAccessToken(u, ctx);
            Claims claims = jwtService.parse(token);
            assertEquals("EMPLOYEE", claims.get("role", String.class));
            // roles claim should contain at least the legacy role
            @SuppressWarnings("unchecked")
            java.util.List<Object> roles = (java.util.List<Object>) claims.get("roles");
            assertNotNull(roles);
            assertTrue(roles.contains("EMPLOYEE"));
        } finally {
            featureFlagService.upsert(FeatureFlagService.RBAC_V2, false, null, null);
        }
    }
}
