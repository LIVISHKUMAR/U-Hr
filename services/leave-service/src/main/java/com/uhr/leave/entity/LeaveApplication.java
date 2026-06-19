package com.uhr.leave.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "leave_applications")
public class LeaveApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID employeeId;
    @Column(nullable = false)
    private UUID leaveTypeId;
    @Column(nullable = false)
    private LocalDate fromDate;
    @Column(nullable = false)
    private LocalDate toDate;
    private Double numberOfDays;
    private String reason;
    private String documentUrl;
    private String contactDuringLeave;
    private String status;
    private UUID approverId;
    private String approverComment;
    private LocalDate approvedAt;
    private UUID companyId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Phase 1.4 additions
    private UUID policyId;
    private UUID approvalRequestId;
    private String workflowStatus = "NOT_SUBMITTED";
    private Double workingDays;
    private Double holidayDays = 0.0;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
        if (numberOfDays == null && fromDate != null && toDate != null) {
            numberOfDays = (double) (toDate.toEpochDay() - fromDate.toEpochDay() + 1);
        }
    }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
