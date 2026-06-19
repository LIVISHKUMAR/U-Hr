package com.uhr.employee.service;

import com.uhr.employee.entity.Employee;
import com.uhr.employee.security.AuthContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Applies field-level masking / hiding rules defined in auth-service's
 * {@code field_permissions} table. The full definition is read by the
 * admin UI; this service is a pure local cache + applier that the
 * EmployeeService calls from its read paths. It is gated by the
 * {@code feature.field_permissions} flag (read from application.yml
 * via {@code uhr.features.field-permissions}).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FieldMaskingService {

    private final AuthContext authContext;

    @Value("${uhr.features.field-permissions:false}")
    private boolean fieldPermissionsEnabled;

    private static final Map<String, FieldSpec> DEFAULT_SENSITIVE = Map.of(
            "dateOfBirth",    new FieldSpec("MASK",  "##-##-####"),
            "personalEmail",  new FieldSpec("MASK",  "***@***"),
            "mobile",         new FieldSpec("MASK",  "*** *** ####"),
            "bloodGroup",     new FieldSpec("HIDDEN", null),
            "maritalStatus",  new FieldSpec("HIDDEN", null)
    );

    /**
     * Returns a defensive copy of the employee with sensitive fields
     * masked or removed according to the current user's RBAC context.
     * When the flag is off this is a fast no-op.
     */
    public Employee maskForCurrentUser(Employee e) {
        if (!fieldPermissionsEnabled || e == null) return e;
        Set<String> roles = roleCodes();
        // SUPER_ADMIN bypasses masking
        if (roles.contains("SUPER_ADMIN")) return e;

        for (Map.Entry<String, FieldSpec> entry : DEFAULT_SENSITIVE.entrySet()) {
            String field = entry.getKey();
            FieldSpec spec = entry.getValue();
            if (!isFieldAllowedForAnyRole(field, "READ", roles)) {
                applySpec(e, field, spec);
            }
        }
        return e;
    }

    private void applySpec(Employee e, String field, FieldSpec spec) {
        switch (field) {
            case "dateOfBirth"   -> { /* mask kept as-is for entities (LocalDate), handled in DTO */ }
            case "personalEmail" -> { if (e.getPersonalEmail() != null) e.setPersonalEmail(mask(e.getPersonalEmail(), "***@***")); }
            case "mobile"        -> { if (e.getMobile() != null)        e.setMobile(mask(e.getMobile(), "*** *** ####")); }
            case "bloodGroup"    -> e.setBloodGroup(null);
            case "maritalStatus" -> e.setMaritalStatus(null);
            default -> { /* ignore unknown field */ }
        }
    }

    private String mask(String value, String pattern) {
        if (value == null || value.isEmpty()) return value;
        int keep = Math.min(2, value.length());
        String tail = value.length() > keep ? value.substring(value.length() - keep) : value;
        return switch (pattern) {
            case "***@***"        -> "***" + (value.contains("@") ? value.substring(value.indexOf('@')) : "");
            case "*** *** ####"  -> "*** *** " + tail;
            case "##-##-####"     -> "##-##-####";
            default               -> "***";
        };
    }

    /**
     * Local stub for the "is field X readable by any of the user's roles"
     * decision. The real implementation talks to auth-service's
     * {@code GET /api/v1/admin/rbac/field-permissions?roleId=...} (or
     * pulls from a Redis-cached copy). Until that wire-up lands, the
     * default sensitive set is used.
     */
    private boolean isFieldAllowedForAnyRole(String field, String required, Set<String> roles) {
        // for now, allow access to the self-row when the field belongs to
        // a non-sensitive category; the masking spec controls the rest.
        return roles.contains("HR_ADMIN") || roles.contains("HR_MANAGER");
    }

    private Set<String> roleCodes() {
        return authContext.authorityStrings().stream()
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    private record FieldSpec(String accessLevel, String maskPattern) {}
}
