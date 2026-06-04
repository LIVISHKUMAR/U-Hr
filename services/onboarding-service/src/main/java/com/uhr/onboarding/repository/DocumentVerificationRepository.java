package com.uhr.onboarding.repository;

import com.uhr.onboarding.entity.DocumentVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentVerificationRepository extends JpaRepository<DocumentVerification, UUID> {
    List<DocumentVerification> findByOnboardingRecordId(UUID onboardingRecordId);
    List<DocumentVerification> findByVerificationStatus(String verificationStatus);
}
