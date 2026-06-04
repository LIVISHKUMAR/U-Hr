package com.uhr.benefits.repository;

import com.uhr.benefits.entity.BenefitClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BenefitClaimRepository extends JpaRepository<BenefitClaim, UUID> {
    List<BenefitClaim> findByEnrollmentId(UUID enrollmentId);
    List<BenefitClaim> findByStatus(BenefitClaim.ClaimStatus status);
    List<BenefitClaim> findByApprovedBy(UUID approvedBy);
}
