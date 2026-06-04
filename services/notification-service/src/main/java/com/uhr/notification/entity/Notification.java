package com.uhr.notification.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String recipientType;

    @Column(nullable = false)
    private String recipientId;

    private String recipientEmail;

    private String recipientPhone;

    @Column(nullable = false)
    private String channel;

    @Column(nullable = false)
    private String subject;

    @Column(length = 4000)
    private String body;

    private String templateKey;

    private String templateVariables;

    @Column(nullable = false)
    private String status = "PENDING";

    private Integer retryCount = 0;

    private String errorMessage;

    private LocalDateTime sentAt;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
