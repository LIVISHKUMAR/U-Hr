package com.uhr.separation.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.UUID;
@Data
@NoArgsConstructor
@Entity
@Table(name = "clearance_items")
public class ClearanceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID separationId;
    @Column(nullable = false)
    private String department;
    private String task;
    private boolean isCompleted;
    private UUID completedBy;
    private LocalDate completedAt;
    private String notes;
}
