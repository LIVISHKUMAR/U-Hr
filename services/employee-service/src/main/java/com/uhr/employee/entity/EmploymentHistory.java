package com.uhr.employee.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Append-only audit of every job-related change for an employee. Each
 * row represents a state transition (HIRE, TRANSFER, PROMOTION,
 * DEMOTION, SALARY_CHANGE, SEPARATION, STATUS_CHANGE) with effective
 * dating. The current snapshot is in {@link EmployeeJobDetails}.
 */
@Entity
@Table(name = "employment_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmploymentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "change_type", nullable = false, length = 40)
    private String changeType;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "position_id")
    private UUID positionId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "job_title_id")
    private UUID jobTitleId;

    @Column(name = "reporting_manager_id")
    private UUID reportingManagerId;

    @Column(name = "location_id")
    private UUID locationId;

    @Column(name = "employment_type", length = 50)
    private String employmentType;

    @Column(name = "employment_status", length = 50)
    private String employmentStatus;

    @Column(name = "work_mode", length = 50)
    private String workMode;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
