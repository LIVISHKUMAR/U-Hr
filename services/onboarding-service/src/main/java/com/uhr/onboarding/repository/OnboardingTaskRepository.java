package com.uhr.onboarding.repository;

import com.uhr.onboarding.entity.OnboardingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, UUID> {
    List<OnboardingTask> findByOnboardingRecordId(UUID onboardingRecordId);
    List<OnboardingTask> findByAssignedTo(String assignedTo);
    List<OnboardingTask> findByStatus(String status);
}
