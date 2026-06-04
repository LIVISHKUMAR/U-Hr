package com.uhr.separation.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;
@Data
@NoArgsConstructor
@Entity
@Table(name = "exit_interviews")
public class ExitInterview {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID separationId;
    @Column(columnDefinition = "TEXT")
    private String responses;
    private UUID conductedBy;
    private LocalDateTime conductedAt;
    @Column(columnDefinition = "TEXT")
    private String overallFeedback;
}
