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
 * Current job snapshot (1:1 with {@link Employee}). All historical
 * changes to this row are appended to {@link EmploymentHistory}.
 */
@Entity
@Table(name = "employee_job_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeJobDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "employee_id", nullable = false, unique = true)
    private UUID employeeId;

    @Column(name = "position_id")
    private UUID positionId;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "job_title_id")
    private UUID jobTitleId;

    @Column(name = "reporting_manager_id")
    private UUID reportingManagerId;

    @Column(name = "legal_entity_id")
    private UUID legalEntityId;

    @Column(name = "team_id")
    private UUID teamId;

    @Column(name = "location_id")
    private UUID locationId;

    @Column(name = "employment_type", length = 50)
    private String employmentType;

    @Column(name = "employment_status", length = 50)
    private String employmentStatus;

    @Column(name = "work_mode", length = 50)
    private String workMode;

    @Column(name = "date_of_joining")
    private LocalDate dateOfJoining;

    @Column(name = "confirmation_date")
    private LocalDate confirmationDate;

    @Column(name = "probation_end_date")
    private LocalDate probationEndDate;

    @Column(name = "notice_period_days")
    private Integer noticePeriodDays;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (effectiveFrom == null) effectiveFrom = LocalDate.now();
        if (employmentStatus == null) employmentStatus = "Active";
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
