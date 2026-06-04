package com.uhr.onboarding.repository;

import com.uhr.onboarding.entity.OnboardingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OnboardingRecordRepository extends JpaRepository<OnboardingRecord, UUID> {
    List<OnboardingRecord> findByCompanyId(UUID companyId);
    List<OnboardingRecord> findByEmployeeId(UUID employeeId);
    List<OnboardingRecord> findByStage(String stage);
    List<OnboardingRecord> findByStatus(String status);
}
