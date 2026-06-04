package com.uhr.benefits.service;

import com.uhr.benefits.entity.*;
import com.uhr.benefits.exception.ResourceNotFoundException;
import com.uhr.benefits.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BenefitsService {

    private final BenefitPlanRepository planRepository;
    private final BenefitEnrollmentRepository enrollmentRepository;
    private final BenefitClaimRepository claimRepository;

    // --- Plans ---

    public List<BenefitPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public BenefitPlan getPlanById(UUID id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BenefitPlan not found with id: " + id));
    }

    public BenefitPlan createPlan(BenefitPlan plan) {
        return planRepository.save(plan);
    }

    public BenefitPlan updatePlan(UUID id, BenefitPlan updated) {
        BenefitPlan existing = getPlanById(id);
        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setDescription(updated.getDescription());
        existing.setCoverageAmount(updated.getCoverageAmount());
        existing.setEmployerContribution(updated.getEmployerContribution());
        existing.setEmployeeContribution(updated.getEmployeeContribution());
        existing.setEnrollmentStartDate(updated.getEnrollmentStartDate());
        existing.setEnrollmentEndDate(updated.getEnrollmentEndDate());
        existing.setIsActive(updated.getIsActive());
        return planRepository.save(existing);
    }

    public void deletePlan(UUID id) {
        getPlanById(id);
        planRepository.deleteById(id);
    }

    public List<BenefitPlan> getPlansByCompany(UUID companyId) {
        return planRepository.findByCompanyId(companyId);
    }

    // --- Enrollments ---

    public List<BenefitEnrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public BenefitEnrollment getEnrollmentById(UUID id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BenefitEnrollment not found with id: " + id));
    }

    public BenefitEnrollment createEnrollment(BenefitEnrollment enrollment) {
        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public BenefitEnrollment updateEnrollmentStatus(UUID id, BenefitEnrollment.EnrollmentStatus status) {
        BenefitEnrollment enrollment = getEnrollmentById(id);
        enrollment.setStatus(status);
        return enrollmentRepository.save(enrollment);
    }

    public List<BenefitEnrollment> getEnrollmentsByEmployee(UUID employeeId) {
        return enrollmentRepository.findByEmployeeId(employeeId);
    }

    public List<BenefitEnrollment> getEnrollmentsByPlan(UUID planId) {
        return enrollmentRepository.findByPlanId(planId);
    }

    // --- Claims ---

    public List<BenefitClaim> getAllClaims() {
        return claimRepository.findAll();
    }

    public BenefitClaim getClaimById(UUID id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BenefitClaim not found with id: " + id));
    }

    public BenefitClaim createClaim(BenefitClaim claim) {
        claim.setStatus(BenefitClaim.ClaimStatus.SUBMITTED);
        return claimRepository.save(claim);
    }

    @Transactional
    public BenefitClaim processClaim(UUID id, BenefitClaim.ClaimStatus status, UUID approvedBy) {
        BenefitClaim claim = getClaimById(id);
        claim.setStatus(status);
        claim.setApprovedBy(approvedBy);
        return claimRepository.save(claim);
    }

    public List<BenefitClaim> getClaimsByEnrollment(UUID enrollmentId) {
        return claimRepository.findByEnrollmentId(enrollmentId);
    }
}
