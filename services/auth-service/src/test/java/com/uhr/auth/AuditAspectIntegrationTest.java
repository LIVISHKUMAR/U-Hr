package com.uhr.auth;

import com.uhr.auth.audit.AuditLog;
import com.uhr.auth.audit.AuditLogRepository;
import com.uhr.auth.audit.AuditService;
import com.uhr.auth.entity.User;
import com.uhr.auth.rbac.service.FeatureFlagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Smoke-test for the Phase 1.2 audit pipeline. Verifies that
 * {@link AuditService} writes a structured row when the
 * {@code feature.audit.extended} flag is on and skips it when off.
 */
@SpringBootTest
@ActiveProfiles("test")
class AuditAspectIntegrationTest {

    @Autowired
    private AuditService auditService;

    @Autowired
    private AuditLogRepository repository;

    @Autowired
    private FeatureFlagService featureFlagService;

    @Test
    void recordsSuccessWhenFlagIsOn() {
        featureFlagService.upsert(FeatureFlagService.AUDIT_EXTENDED, true, null, null);
        long before = repository.count();
        auditService.recordSuccess("TEST_AUDIT", "test", "User", null, null,
                java.util.Map.of("k", "v"));
        long after = repository.count();
        assertEquals(before + 1, after);
        AuditLog last = repository.findAll(
                org.springframework.data.domain.PageRequest.of(0, 1,
                        org.springframework.data.domain.Sort.by("createdAt").descending()))
                .getContent().get(0);
        assertEquals("SUCCESS", last.getOutcome());
        assertEquals("TEST_AUDIT", last.getAction());
        assertEquals("test", last.getModule());
        featureFlagService.upsert(FeatureFlagService.AUDIT_EXTENDED, false, null, null);
    }

    @Test
    void noOpWhenFlagIsOff() {
        featureFlagService.upsert(FeatureFlagService.AUDIT_EXTENDED, false, null, null);
        long before = repository.count();
        auditService.recordSuccess("SHOULD_NOT_PERSIST", "test", "User", null, null, null);
        assertEquals(before, repository.count());
    }
}
