package com.uhr.leave.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "leave_balances")
public class LeaveBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID employeeId;
    @Column(nullable = false)
    private UUID leaveTypeId;
    private BigDecimal openingBalance = BigDecimal.ZERO;
    private BigDecimal accruedBalance = BigDecimal.ZERO;
    private BigDecimal availedBalance = BigDecimal.ZERO;
    private BigDecimal availableBalance = BigDecimal.ZERO;
    private BigDecimal carryForwarded = BigDecimal.ZERO;
    private BigDecimal encashed = BigDecimal.ZERO;
    private Integer year;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Phase 1.4 additions
    private UUID policyId;
    private java.time.LocalDate lastAccrualDate;
    private java.time.LocalDate carryForwardExpiry;

    @PrePersist
    protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
