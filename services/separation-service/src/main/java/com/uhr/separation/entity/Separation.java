package com.uhr.separation.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
@Data
@NoArgsConstructor
@Entity
@Table(name = "separations")
public class Separation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID employeeId;
    @Column(nullable = false)
    private String type;
    private LocalDate noticePeriodStart;
    private LocalDate noticePeriodEnd;
    private LocalDate lastWorkingDay;
    private String reason;
    @Column(nullable = false)
    private String status;
    private boolean isNoticePeriodBuyout;
    private Double buyoutAmount;
    private LocalDateTime approvedAt;
    @Column(nullable = false)
    private UUID companyId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @PrePersist
    protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
