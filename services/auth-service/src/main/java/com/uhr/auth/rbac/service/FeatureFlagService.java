package com.uhr.auth.rbac.service;

import com.uhr.auth.rbac.entity.FeatureFlag;
import com.uhr.auth.rbac.repository.FeatureFlagRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Centralised reader / writer for the {@code feature_flags} table. Values
 * are cached in-process for 30 seconds to avoid per-request DB hits in hot
 * paths such as the {@link com.uhr.auth.security.JwtAuthFilter}. Writes
 * (toggles via the admin API) invalidate the cache immediately.
 *
 * Well-known flag keys:
 * <ul>
 *   <li>{@code feature.rbac.v2}</li>
 *   <li>{@code feature.audit.extended}</li>
 *   <li>{@code feature.field_permissions}</li>
 *   <li>{@code feature.login_audit}</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    public static final String RBAC_V2            = "feature.rbac.v2";
    public static final String AUDIT_EXTENDED     = "feature.audit.extended";
    public static final String FIELD_PERMISSIONS  = "feature.field_permissions";
    public static final String LOGIN_AUDIT        = "feature.login_audit";

    private static final Duration CACHE_TTL = Duration.ofSeconds(30);

    private final FeatureFlagRepository repository;
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    public boolean isEnabled(String flagKey) {
        Cached c = cache.get(flagKey);
        Instant now = Instant.now();
        if (c != null && c.expiresAt.isAfter(now)) {
            return c.enabled;
        }
        boolean enabled = repository.findByFlagKey(flagKey)
                .map(FeatureFlag::getEnabled)
                .orElse(false);
        cache.put(flagKey, new Cached(enabled, now.plus(CACHE_TTL)));
        return enabled;
    }

    public Map<String, Boolean> snapshot() {
        Map<String, Boolean> result = new HashMap<>();
        repository.findAll().forEach(f -> result.put(f.getFlagKey(), Boolean.TRUE.equals(f.getEnabled())));
        return result;
    }

    @Transactional
    public FeatureFlag upsert(String flagKey, boolean enabled, String description, UUID updatedBy) {
        FeatureFlag flag = repository.findByFlagKey(flagKey).orElseGet(() -> {
            FeatureFlag f = new FeatureFlag();
            f.setFlagKey(flagKey);
            f.setScope("GLOBAL");
            f.setDescription(description);
            return f;
        });
        flag.setEnabled(enabled);
        if (description != null) flag.setDescription(description);
        flag.setUpdatedBy(updatedBy);
        FeatureFlag saved = repository.save(flag);
        cache.remove(flagKey);
        log.info("Feature flag [{}] set to enabled={} by user={}", flagKey, enabled, updatedBy);
        return saved;
    }

    /** Force-clear the cache (useful in tests or after bulk DB changes). */
    public void invalidate() {
        cache.clear();
    }

    public List<FeatureFlag> listAll() {
        return repository.findAll();
    }

    public Optional<FeatureFlag> findByKey(String flagKey) {
        return repository.findByFlagKey(flagKey);
    }

    private record Cached(boolean enabled, Instant expiresAt) {}
}
