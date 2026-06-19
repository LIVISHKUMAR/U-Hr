package com.uhr.approval.repository;

import com.uhr.approval.entity.ApprovalDelegation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprovalDelegationRepository extends JpaRepository<ApprovalDelegation, UUID> {

    @Query("""
        SELECT d FROM ApprovalDelegation d
        WHERE d.delegatorId = :delegatorId
          AND d.isActive = true
          AND d.effectiveFrom <= :asOf
          AND d.effectiveTo >= :asOf
          AND (d.workflowKey IS NULL OR d.workflowKey = :workflowKey)
        """)
    List<ApprovalDelegation> findActiveFor(@Param("delegatorId") UUID delegatorId,
                                           @Param("workflowKey") String workflowKey,
                                           @Param("asOf") LocalDate asOf);

    List<ApprovalDelegation> findByDelegatorIdAndIsActiveTrue(UUID delegatorId);

    Optional<ApprovalDelegation> findFirstByDelegatorIdAndDelegateIdAndIsActiveTrueOrderByEffectiveFromDesc(
            UUID delegatorId, UUID delegateId);
}
