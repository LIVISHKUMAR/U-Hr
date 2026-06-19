package com.uhr.auth.config;

import com.uhr.auth.rbac.entity.Permission;
import com.uhr.auth.rbac.entity.Role;
import com.uhr.auth.rbac.entity.RolePermission;
import com.uhr.auth.rbac.entity.UserRole;
import com.uhr.auth.rbac.repository.PermissionRepository;
import com.uhr.auth.rbac.repository.RolePermissionRepository;
import com.uhr.auth.rbac.repository.RoleRepository;
import com.uhr.auth.rbac.repository.UserRoleRepository;
import com.uhr.auth.repository.UserRepository;
import com.uhr.auth.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Seeds the canonical role/permission catalogue and assigns the
 * SUPER_ADMIN system role to the bootstrap admin user (admin@uhr).
 *
 * Idempotent: every {@code upsert} is guarded by an
 * {@code existsByCodeAndCompanyIdIsNull} / {@code existsByCode} check.
 * Runs after {@link DataSeeder} via {@code @Order(LOWEST_PRECEDENCE)}.
 */
@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@RequiredArgsConstructor
public class RbacSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /** Map of system role code -> (human name, list of permission codes). */
    private static final Map<String, RoleSpec> SYSTEM_ROLES = new LinkedHashMap<>();
    static {
        SYSTEM_ROLES.put("SUPER_ADMIN", new RoleSpec("Super Administrator",
                List.of(
                        // every functional permission
                        "employee.read","employee.write","employee.delete",
                        "attendance.read","attendance.write","attendance.approve",
                        "leave.read","leave.write","leave.approve",
                        "payroll.read","payroll.write","payroll.run","payroll.approve",
                        "recruitment.read","recruitment.write",
                        "performance.read","performance.write","performance.approve",
                        "training.read","training.write",
                        "benefits.read","benefits.write",
                        "compliance.read","compliance.approve",
                        "separation.read","separation.write",
                        "onboarding.read","onboarding.write",
                        "analytics.read",
                        "approval.read","approval.manage",
                        // plus rbac + settings + feature flags + audit
                        "rbac.role.read","rbac.role.manage",
                        "rbac.permission.read","rbac.permission.manage",
                        "rbac.user_role.read","rbac.user_role.manage",
                        "rbac.field.read","rbac.field.manage",
                        "settings.read","settings.write",
                        "feature_flag.manage",
                        "audit.read"
                )));
        SYSTEM_ROLES.put("HR_ADMIN", new RoleSpec("HR Administrator",
                List.of(
                        "employee.read","employee.write",
                        "attendance.read","attendance.approve",
                        "leave.read","leave.approve",
                        "payroll.read",
                        "recruitment.read","recruitment.write",
                        "performance.read",
                        "training.read","training.write",
                        "benefits.read","benefits.write",
                        "compliance.read",
                        "separation.read","separation.write",
                        "onboarding.read","onboarding.write",
                        "analytics.read",
                        "approval.read","approval.manage",
                        "rbac.role.read","rbac.permission.read","rbac.user_role.read","rbac.field.read",
                        "settings.read",
                        "audit.read"
                )));
        SYSTEM_ROLES.put("HR_MANAGER", new RoleSpec("HR Manager",
                List.of(
                        "employee.read","employee.write",
                        "attendance.read",
                        "leave.read","leave.approve",
                        "payroll.read",
                        "recruitment.read",
                        "performance.read",
                        "training.read",
                        "benefits.read",
                        "compliance.read",
                        "onboarding.read","onboarding.write",
                        "analytics.read",
                        "approval.read"
                )));
        SYSTEM_ROLES.put("HR_EXECUTIVE", new RoleSpec("HR Executive",
                List.of(
                        "employee.read",
                        "attendance.read",
                        "leave.read",
                        "payroll.read",
                        "analytics.read"
                )));
        SYSTEM_ROLES.put("PAYROLL_MANAGER", new RoleSpec("Payroll Manager",
                List.of(
                        "employee.read",
                        "attendance.read","attendance.approve",
                        "leave.read",
                        "payroll.read","payroll.write","payroll.run","payroll.approve",
                        "benefits.read",
                        "analytics.read"
                )));
        SYSTEM_ROLES.put("MANAGER", new RoleSpec("People Manager",
                List.of(
                        "employee.read",
                        "attendance.read",
                        "leave.read","leave.approve",
                        "performance.read",
                        "analytics.read"
                )));
        SYSTEM_ROLES.put("TEAM_LEAD", new RoleSpec("Team Lead",
                List.of(
                        "employee.read",
                        "attendance.read",
                        "leave.read","leave.approve"
                )));
        SYSTEM_ROLES.put("EMPLOYEE", new RoleSpec("Employee",
                List.of(
                        "employee.read",
                        "attendance.read",
                        "leave.read"
                )));
        SYSTEM_ROLES.put("AUDITOR", new RoleSpec("Compliance Auditor",
                List.of(
                        "employee.read",
                        "attendance.read",
                        "leave.read",
                        "payroll.read",
                        "compliance.read",
                        "audit.read"
                )));
    }

    private static final Map<String, String> PERMISSIONS = new LinkedHashMap<>();
    static {
        // (code, description) for the canonical permission catalogue
        PERMISSIONS.put("employee.read",       "View employee records");
        PERMISSIONS.put("employee.write",      "Create or update employee records");
        PERMISSIONS.put("employee.delete",     "Delete employee records");
        PERMISSIONS.put("attendance.read",     "View attendance data");
        PERMISSIONS.put("attendance.write",    "Record attendance");
        PERMISSIONS.put("attendance.approve",  "Approve attendance");
        PERMISSIONS.put("leave.read",          "View leave data");
        PERMISSIONS.put("leave.write",         "Create or update leave");
        PERMISSIONS.put("leave.approve",       "Approve leave");
        PERMISSIONS.put("payroll.read",        "View payroll data");
        PERMISSIONS.put("payroll.write",       "Update payroll records");
        PERMISSIONS.put("payroll.run",         "Trigger payroll runs");
        PERMISSIONS.put("payroll.approve",     "Approve payroll runs");
        PERMISSIONS.put("recruitment.read",    "View recruitment data");
        PERMISSIONS.put("recruitment.write",   "Manage job postings / candidates");
        PERMISSIONS.put("performance.read",    "View performance reviews");
        PERMISSIONS.put("performance.write",   "Submit performance reviews");
        PERMISSIONS.put("performance.approve", "Approve performance reviews");
        PERMISSIONS.put("training.read",       "View training records");
        PERMISSIONS.put("training.write",      "Manage training programs");
        PERMISSIONS.put("benefits.read",       "View benefits data");
        PERMISSIONS.put("benefits.write",      "Manage benefits");
        PERMISSIONS.put("compliance.read",     "View compliance data");
        PERMISSIONS.put("compliance.approve",  "Approve compliance events");
        PERMISSIONS.put("separation.read",     "View separation records");
        PERMISSIONS.put("separation.write",    "Manage separation");
        PERMISSIONS.put("onboarding.read",     "View onboarding");
        PERMISSIONS.put("onboarding.write",    "Manage onboarding");
        PERMISSIONS.put("analytics.read",      "View analytics dashboards");
        PERMISSIONS.put("approval.read",       "View approval queue");
        PERMISSIONS.put("approval.manage",     "Act on approval queue");
        PERMISSIONS.put("rbac.role.read",      "View roles");
        PERMISSIONS.put("rbac.role.manage",    "Create / update / delete roles");
        PERMISSIONS.put("rbac.permission.read","View permissions");
        PERMISSIONS.put("rbac.permission.manage","Create / update / delete permissions");
        PERMISSIONS.put("rbac.user_role.read","View user-role assignments");
        PERMISSIONS.put("rbac.user_role.manage","Assign / revoke user roles");
        PERMISSIONS.put("rbac.field.read",    "View field-level permissions");
        PERMISSIONS.put("rbac.field.manage",  "Configure field-level permissions");
        PERMISSIONS.put("settings.read",       "View tenant settings");
        PERMISSIONS.put("settings.write",      "Update tenant settings");
        PERMISSIONS.put("feature_flag.manage","Toggle feature flags");
        PERMISSIONS.put("audit.read",          "View audit logs");
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedPermissions();
        seedRolesAndMappings();
        assignBootstrapAdmin();
    }

    private void seedPermissions() {
        int created = 0;
        for (Map.Entry<String, String> e : PERMISSIONS.entrySet()) {
            String code = e.getKey();
            String desc = e.getValue();
            if (permissionRepository.existsByCode(code)) continue;
            Permission p = new Permission();
            p.setCode(code);
            int dot = code.indexOf('.');
            p.setResource(dot > 0 ? code.substring(0, dot) : code);
            p.setAction(dot > 0 ? code.substring(dot + 1) : "");
            p.setDescription(desc);
            p.setIsSystem(true);
            permissionRepository.save(p);
            created++;
        }
        if (created > 0) log.info("Seeded {} RBAC permissions (total catalogue: {})", created, PERMISSIONS.size());
    }

    private void seedRolesAndMappings() {
        int createdRoles = 0;
        int createdMappings = 0;
        for (Map.Entry<String, RoleSpec> e : SYSTEM_ROLES.entrySet()) {
            String code = e.getKey();
            RoleSpec spec = e.getValue();
            Optional<Role> existing = roleRepository.findByCodeAndCompanyIdIsNull(code);
            Role role = existing.orElseGet(() -> {
                Role r = new Role();
                r.setCode(code);
                r.setName(spec.name);
                r.setDescription("System role");
                r.setIsSystem(true);
                r.setIsActive(true);
                Role saved = roleRepository.save(r);
                createdRoles++;
                return saved;
            });
            for (String permCode : spec.permissions) {
                if (rolePermissionRepository.findAllByRoleId(role.getId()).stream()
                        .anyMatch(rp -> {
                            // can't know perm id yet; map via repository indirection below
                            return false;
                        })) {
                    // ignore – we'll rewrite via direct save below
                }
                Optional<Permission> p = permissionRepository.findByCode(permCode);
                if (p.isEmpty()) {
                    log.warn("Skipping missing permission {} for role {}", permCode, code);
                    continue;
                }
                UUID pid = p.get().getId();
                boolean already = rolePermissionRepository.findAllByRoleId(role.getId()).stream()
                        .anyMatch(rp -> rp.getPermissionId().equals(pid));
                if (already) continue;
                RolePermission rp = new RolePermission();
                rp.setRoleId(role.getId());
                rp.setPermissionId(pid);
                rolePermissionRepository.save(rp);
                createdMappings++;
            }
        }
        if (createdRoles > 0 || createdMappings > 0) {
            log.info("Seeded {} new system roles and {} new role-permission mappings", createdRoles, createdMappings);
        }
    }

    private void assignBootstrapAdmin() {
        Optional<User> admin = userRepository.findByUsername("admin@uhr");
        if (admin.isEmpty()) {
            log.info("Bootstrap admin user not found yet (DataSeeder may not have run) – skipping role assignment");
            return;
        }
        User adminUser = admin.get();
        Optional<Role> superAdmin = roleRepository.findByCodeAndCompanyIdIsNull("SUPER_ADMIN");
        if (superAdmin.isEmpty()) {
            log.warn("SUPER_ADMIN role missing – cannot assign bootstrap admin");
            return;
        }
        UUID rid = superAdmin.get().getId();
        boolean already = userRoleRepository.findAllByUserId(adminUser.getId()).stream()
                .anyMatch(ur -> ur.getRoleId().equals(rid));
        if (already) return;
        UserRole ur = new UserRole();
        ur.setUserId(adminUser.getId());
        ur.setRoleId(rid);
        ur.setCompanyId(adminUser.getCompanyId());
        ur.setEffectiveFrom(LocalDate.now());
        ur.setEffectiveTo(null);
        ur.setIsActive(true);
        userRoleRepository.save(ur);
        log.info("Assigned SUPER_ADMIN to bootstrap admin user (userId={})", adminUser.getId());
    }

    private record RoleSpec(String name, List<String> permissions) {}
}
