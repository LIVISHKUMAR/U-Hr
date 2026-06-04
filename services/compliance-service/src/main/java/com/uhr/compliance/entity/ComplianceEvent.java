package com.uhr.compliance.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "compliance_events")
public class ComplianceEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String eventName;

    @Column(nullable = false)
    private String category;

    private String description;

    @Column(nullable = false)
    private String regulation;

    @Column(nullable = false)
    private LocalDate dueDate;

    private String frequency;

    private Integer reminderDaysBefore = 7;

    @Column(nullable = false)
    private String status = "UPCOMING";

    private String assignedTo;

    private String severity;

    private LocalDate completionDate;

    private String completionNotes;

    private String filingLocation;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = LocalDateTime.now(); }
}
