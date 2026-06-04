package com.uhr.compliance.service;

import com.uhr.compliance.entity.*;
import com.uhr.compliance.exception.ResourceNotFoundException;
import com.uhr.compliance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplianceService {

    private final ComplianceItemRepository complianceItemRepository;
    private final GrievanceRepository grievanceRepository;
    private final PolicyRepository policyRepository;

    // --- Compliance Items ---

    public List<ComplianceItem> getAllComplianceItems() {
        return complianceItemRepository.findAll();
    }

    public ComplianceItem getComplianceItemById(UUID id) {
        return complianceItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ComplianceItem not found with id: " + id));
    }

    public ComplianceItem createComplianceItem(ComplianceItem item) {
        if (item.getStatus() == null) {
            item.setStatus(ComplianceItem.ComplianceStatus.PENDING);
        }
        return complianceItemRepository.save(item);
    }

    public ComplianceItem updateComplianceItem(UUID id, ComplianceItem updated) {
        ComplianceItem existing = getComplianceItemById(id);
        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setDescription(updated.getDescription());
        existing.setDueDate(updated.getDueDate());
        existing.setFilingDate(updated.getFilingDate());
        existing.setStatus(updated.getStatus());
        existing.setAmount(updated.getAmount());
        return complianceItemRepository.save(existing);
    }

    @Transactional
    public ComplianceItem markAsFiled(UUID id, LocalDate filingDate) {
        ComplianceItem item = getComplianceItemById(id);
        item.setStatus(ComplianceItem.ComplianceStatus.FILED);
        item.setFilingDate(filingDate);
        return complianceItemRepository.save(item);
    }

    public void deleteComplianceItem(UUID id) {
        getComplianceItemById(id);
        complianceItemRepository.deleteById(id);
    }

    public List<ComplianceItem> getComplianceItemsByCompany(UUID companyId) {
        return complianceItemRepository.findByCompanyId(companyId);
    }

    // --- Grievances ---

    public List<Grievance> getAllGrievances() {
        return grievanceRepository.findAll();
    }

    public Grievance getGrievanceById(UUID id) {
        return grievanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grievance not found with id: " + id));
    }

    public Grievance createGrievance(Grievance grievance) {
        grievance.setStatus(Grievance.GrievanceStatus.SUBMITTED);
        return grievanceRepository.save(grievance);
    }

    @Transactional
    public Grievance updateGrievanceStatus(UUID id, Grievance.GrievanceStatus status, String resolution) {
        Grievance grievance = getGrievanceById(id);
        grievance.setStatus(status);
        if (resolution != null) {
            grievance.setResolution(resolution);
        }
        return grievanceRepository.save(grievance);
    }

    @Transactional
    public Grievance assignGrievance(UUID id, UUID assignedTo) {
        Grievance grievance = getGrievanceById(id);
        grievance.setAssignedTo(assignedTo);
        grievance.setStatus(Grievance.GrievanceStatus.INVESTIGATING);
        return grievanceRepository.save(grievance);
    }

    public List<Grievance> getGrievancesByEmployee(UUID employeeId) {
        return grievanceRepository.findByEmployeeId(employeeId);
    }

    // --- Policies ---

    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public Policy getPolicyById(UUID id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id: " + id));
    }

    public Policy createPolicy(Policy policy) {
        return policyRepository.save(policy);
    }

    public Policy updatePolicy(UUID id, Policy updated) {
        Policy existing = getPolicyById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setVersion(updated.getVersion());
        existing.setContentUrl(updated.getContentUrl());
        existing.setIsMandatory(updated.getIsMandatory());
        existing.setEffectiveDate(updated.getEffectiveDate());
        return policyRepository.save(existing);
    }

    public void deletePolicy(UUID id) {
        getPolicyById(id);
        policyRepository.deleteById(id);
    }

    public List<Policy> getPoliciesByCompany(UUID companyId) {
        return policyRepository.findByCompanyId(companyId);
    }
}
