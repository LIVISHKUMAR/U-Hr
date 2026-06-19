package com.uhr.onboarding.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "onboarding_records")
public class OnboardingRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private UUID companyId;

    private String stage;

    private LocalDate joiningDate;

    private String employmentType;

    private String workLocation;

    private String reportingManagerId;

    private String hrPartnerId;

    private String buddyId;

    private Boolean documentsSubmitted;

    private Boolean backgroundVerificationDone;

    private Boolean equipmentAssigned;

    private Boolean accessGranted;

    private Boolean policyAcknowledged;

    private Boolean orientationCompleted;

    private LocalDate probationStartDate;

    private LocalDate probationEndDate;

    private String probationStatus;

    private LocalDate confirmationDate;

    private String status;

    private String notes;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
        if (status == null) status = "PRE_JOINING";
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
