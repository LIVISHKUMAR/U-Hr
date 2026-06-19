package com.uhr.leave.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "leave_types")
public class LeaveType {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String name;
    private String code;
    private String description;
    private Integer annualEntitlement;
    private Boolean carryForwardAllowed = false;
    private Integer maxCarryForwardDays;
    private Boolean encashmentAllowed = false;
    private String accrualRule;
    private Integer minDaysPerRequest;
    private Integer maxDaysPerRequest;
    private Boolean requiresDocument = false;
    private String applicableGender;
    private String applicableEmploymentTypes;
    private Boolean isActive = true;
    private UUID companyId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String category;
    private Boolean isPaid = true;
    @PrePersist
    protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
