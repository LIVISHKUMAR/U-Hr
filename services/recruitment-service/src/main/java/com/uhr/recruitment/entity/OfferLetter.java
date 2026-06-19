package com.uhr.recruitment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "offer_letters")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OfferLetter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "candidate_id", nullable = false)
    private UUID candidateId;

    @Column(name = "requisition_id", nullable = false)
    private UUID requisitionId;

    @Column(name = "offered_position", nullable = false)
    private String offeredPosition;

    @Column(name = "offered_salary")
    private BigDecimal offeredSalary;

    private String currency = "INR";

    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(nullable = false)
    private String status = "DRAFT";

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "signed_path")
    private String signedPath;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "company_id")
    private UUID companyId;

    @Column(name = "created_by")
    private UUID createdBy;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
