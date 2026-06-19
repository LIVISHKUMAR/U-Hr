package com.uhr.employee.service;

import com.uhr.employee.entity.ExpenseClaim;
import com.uhr.employee.entity.ExpenseClaimAttachment;
import com.uhr.employee.repository.ExpenseClaimRepository;
import com.uhr.employee.repository.ExpenseClaimAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseClaimService {

    private final ExpenseClaimRepository claimRepo;
    private final ExpenseClaimAttachmentRepository attachmentRepo;

    @Value("${feature.expense.claims:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    public List<ExpenseClaim> listByEmployee(UUID employeeId) {
        return claimRepo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<ExpenseClaim> listPendingForManager(UUID managerId) {
        return claimRepo.findByManagerIdAndStatusOrderByCreatedAtDesc(managerId, "PENDING");
    }

    public List<ExpenseClaim> listByCompany(UUID companyId, String status) {
        if (status != null) return claimRepo.findByCompanyIdAndStatusOrderByCreatedAtDesc(companyId, status);
        return claimRepo.findByCompanyIdAndStatusOrderByCreatedAtDesc(companyId, null);
    }

    public ExpenseClaim getById(UUID id) {
        return claimRepo.findById(id).orElseThrow(() -> new RuntimeException("Expense claim not found"));
    }

    @Transactional
    public ExpenseClaim create(ExpenseClaim claim) {
        if (!enabled) throw new RuntimeException("Expense claims feature is disabled");
        claim.setStatus("DRAFT");
        return claimRepo.save(claim);
    }

    @Transactional
    public ExpenseClaim update(UUID id, ExpenseClaim patch) {
        ExpenseClaim existing = getById(id);
        if (!"DRAFT".equals(existing.getStatus())) throw new RuntimeException("Can only edit draft claims");
        existing.setClaimType(patch.getClaimType());
        existing.setDescription(patch.getDescription());
        existing.setAmount(patch.getAmount());
        existing.setCurrency(patch.getCurrency());
        existing.setReceiptUrl(patch.getReceiptUrl());
        existing.setExpenseDate(patch.getExpenseDate());
        return claimRepo.save(existing);
    }

    @Transactional
    public ExpenseClaim submit(UUID id) {
        ExpenseClaim claim = getById(id);
        if (!"DRAFT".equals(claim.getStatus())) throw new RuntimeException("Can only submit draft claims");
        claim.setStatus("PENDING");
        return claimRepo.save(claim);
    }

    @Transactional
    public ExpenseClaim managerApprove(UUID id, UUID managerId, String comments) {
        ExpenseClaim claim = getById(id);
        if (!"PENDING".equals(claim.getStatus())) throw new RuntimeException("Claim is not pending");
        claim.setManagerId(managerId);
        claim.setManagerComments(comments);
        claim.setManagerApprovedAt(LocalDateTime.now());
        claim.setStatus("MANAGER_APPROVED");
        return claimRepo.save(claim);
    }

    @Transactional
    public ExpenseClaim financeApprove(UUID id, UUID financeId, String comments) {
        ExpenseClaim claim = getById(id);
        if (!"MANAGER_APPROVED".equals(claim.getStatus())) throw new RuntimeException("Claim not manager-approved");
        claim.setFinanceId(financeId);
        claim.setFinanceComments(comments);
        claim.setFinanceApprovedAt(LocalDateTime.now());
        claim.setStatus("FINANCE_APPROVED");
        return claimRepo.save(claim);
    }

    @Transactional
    public ExpenseClaim reimburse(UUID id, String reference) {
        ExpenseClaim claim = getById(id);
        if (!"FINANCE_APPROVED".equals(claim.getStatus())) throw new RuntimeException("Claim not finance-approved");
        claim.setReimbursementDate(java.time.LocalDate.now());
        claim.setReimbursementReference(reference);
        claim.setStatus("REIMBURSED");
        return claimRepo.save(claim);
    }

    @Transactional
    public ExpenseClaim reject(UUID id, UUID userId, String comments) {
        ExpenseClaim claim = getById(id);
        if ("REIMBURSED".equals(claim.getStatus())) throw new RuntimeException("Cannot reject reimbursed claim");
        claim.setStatus("REJECTED");
        claim.setManagerComments(comments);
        return claimRepo.save(claim);
    }

    @Transactional
    public void delete(UUID id) {
        ExpenseClaim claim = getById(id);
        if (!"DRAFT".equals(claim.getStatus())) throw new RuntimeException("Can only delete draft claims");
        claimRepo.deleteById(id);
    }

    public List<ExpenseClaimAttachment> listAttachments(UUID claimId) {
        return attachmentRepo.findByClaimId(claimId);
    }

    @Transactional
    public ExpenseClaimAttachment addAttachment(ExpenseClaimAttachment att) {
        return attachmentRepo.save(att);
    }

    @Transactional
    public void removeAttachment(UUID id) {
        attachmentRepo.deleteById(id);
    }
}
