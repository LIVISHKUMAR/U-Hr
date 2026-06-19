package com.uhr.auth.audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marker for service / controller methods whose invocation should be
 * captured in the {@code audit_logs} table by {@code AuditAspect}.
 *
 * <p>Attributes map 1:1 to the {@code audit_logs} columns.</p>
 *
 * <pre>{@code
 *   @Auditable(action = "EMPLOYEE_UPDATE", entityType = "Employee", module = "employee")
 *   public Employee update(...) { ... }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Auditable {
    /** Logical action label (e.g. {@code EMPLOYEE_UPDATE}, {@code LOGIN_SUCCESS}). */
    String action();

    /** Entity type affected (e.g. {@code Employee}, {@code Role}). */
    String entityType() default "";

    /** Module / service the action belongs to (e.g. {@code employee}, {@code rbac}). */
    String module() default "";

    /** If true the method args are persisted in {@code metadata} (jsonb). */
    boolean captureArgs() default false;

    /** If true the method return value is persisted in {@code metadata} (jsonb). */
    boolean captureResult() default false;
}
