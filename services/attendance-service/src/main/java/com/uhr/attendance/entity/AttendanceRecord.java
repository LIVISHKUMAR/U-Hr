package com.uhr.attendance.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID employeeId;

    @Column(nullable = false)
    private LocalDate attendanceDate;

    private LocalTime checkInTime;
    private LocalTime checkOutTime;

    private String status; // PRESENT, ABSENT, HALF_DAY, LATE, EARLY_LEAVE, WFH, HOLIDAY, WEEKEND

    private String checkInMethod; // BIOMETRIC, MOBILE, WEB, MANUAL, QR, RFID, GPS
    private String checkOutMethod;
    private String checkInLocation;
    private String checkOutLocation;
    private String checkInIp;
    private String checkOutIp;

    private Double workingHours;
    private Double overtimeHours;

    private Boolean isLate = false;
    private Integer lateMinutes = 0;
    private Boolean isEarlyLeave = false;
    private Boolean isRegularized = false;
    private UUID regularizationId;

    private UUID shiftId;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
