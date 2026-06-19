package com.uhr.employee.controller;

import com.uhr.employee.entity.ExpenseClaim;
import com.uhr.employee.entity.ExpenseClaimAttachment;
import com.uhr.employee.service.ExpenseClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/expense-claims")
@RequiredArgsConstructor
public class ExpenseClaimController {

    private final ExpenseClaimService service;

    @GetMapping
    public ResponseEntity<List<ExpenseClaim>> list(@RequestParam(required = false) UUID employeeId,
                                                   @RequestParam(required = false) UUID managerId,
                                                   @RequestParam(required = false) UUID companyId,
                                                   @RequestParam(required = false) String status) {
        if (employeeId != null) return ResponseEntity.ok(service.listByEmployee(employeeId));
        if (managerId != null) return ResponseEntity.ok(service.listPendingForManager(managerId));
        if (companyId != null) return ResponseEntity.ok(service.listByCompany(companyId, status));
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseClaim> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<ExpenseClaim> create(@RequestBody ExpenseClaim claim) {
        return ResponseEntity.ok(service.create(claim));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseClaim> update(@PathVariable UUID id, @RequestBody ExpenseClaim patch) {
        return ResponseEntity.ok(service.update(id, patch));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ExpenseClaim> submit(@PathVariable UUID id) {
        return ResponseEntity.ok(service.submit(id));
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','HR_MANAGER','MANAGER')")
    public ResponseEntity<ExpenseClaim> managerApprove(@PathVariable UUID id,
                                                       @RequestParam UUID managerId,
                                                       @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(service.managerApprove(id, managerId, body != null ? body.get("comments") : null));
    }

    @PostMapping("/{id}/finance-approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<ExpenseClaim> financeApprove(@PathVariable UUID id,
                                                       @RequestParam UUID financeId,
                                                       @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(service.financeApprove(id, financeId, body != null ? body.get("comments") : null));
    }

    @PostMapping("/{id}/reimburse")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<ExpenseClaim> reimburse(@PathVariable UUID id,
                                                   @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.reimburse(id, body.get("reference")));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ExpenseClaim> reject(@PathVariable UUID id,
                                                @RequestParam UUID userId,
                                                @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(service.reject(id, userId, body != null ? body.get("comments") : null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/attachments")
    public ResponseEntity<List<ExpenseClaimAttachment>> listAttachments(@PathVariable UUID id) {
        return ResponseEntity.ok(service.listAttachments(id));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<ExpenseClaimAttachment> addAttachment(@PathVariable UUID id,
                                                                 @RequestBody ExpenseClaimAttachment att) {
        att.setClaimId(id);
        return ResponseEntity.ok(service.addAttachment(att));
    }

    @DeleteMapping("/attachments/{attId}")
    public ResponseEntity<Void> removeAttachment(@PathVariable UUID attId) {
        service.removeAttachment(attId);
        return ResponseEntity.noContent().build();
    }
}
