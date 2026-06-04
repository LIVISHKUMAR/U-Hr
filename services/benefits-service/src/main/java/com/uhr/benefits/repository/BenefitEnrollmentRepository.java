package com.uhr.benefits.repository;

import com.uhr.benefits.entity.BenefitEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface BenefitEnrollmentRepository extends JpaRepository<BenefitEnrollment, UUID> {
    List<BenefitEnrollment> findByPlanId(UUID planId);
    List<BenefitEnrollment> findByEmployeeId(UUID employeeId);
    List<BenefitEnrollment> findByStatus(BenefitEnrollment.EnrollmentStatus status);
}
