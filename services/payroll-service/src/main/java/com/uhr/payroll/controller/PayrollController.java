package com.uhr.payroll.controller;

import com.uhr.payroll.dto.FnFResponse;
import com.uhr.payroll.entity.PayrollAuditLog;
import com.uhr.payroll.entity.PayrollRun;
import com.uhr.payroll.entity.Payslip;
import com.uhr.payroll.entity.SalaryStructure;
import com.uhr.payroll.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService service;

    @GetMapping("/structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<SalaryStructure> getStructure(@RequestParam UUID employeeId) {
        return service.getSalaryStructure(employeeId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/structures")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<SalaryStructure> createStructure(@RequestBody SalaryStructure s) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createSalaryStructure(s));
    }

    @PutMapping("/structures/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<SalaryStructure> updateStructure(@PathVariable UUID id, @RequestBody SalaryStructure s) {
        return ResponseEntity.ok(service.updateSalaryStructure(id, s));
    }

    @GetMapping("/runs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollRun>> getRuns(
            @RequestParam UUID companyId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(service.findByRun(companyId, month, year));
    }

    @GetMapping("/runs/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollRun>> getEmployeeRuns(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }

    @PostMapping("/runs/calculate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollRun>> calculate(@RequestBody CalculateRequest req) {
        return ResponseEntity.ok(service.calculatePayroll(req.companyId(), req.month(), req.year()));
    }

    @PutMapping("/runs/{id}/lock")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollRun> lock(@PathVariable UUID id) {
        return ResponseEntity.ok(service.lockPayrollRun(id));
    }

    @PutMapping("/runs/{id}/unlock")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollRun> unlock(@PathVariable UUID id) {
        return ResponseEntity.ok(service.unlockPayrollRun(id));
    }

    @GetMapping("/fnf/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<FnFResponse> calculateFnF(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.calculateFnF(employeeId));
    }

    @PostMapping("/payslips/generate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<Payslip> generatePayslip(
            @RequestParam UUID employeeId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.generatePayslip(employeeId, month, year));
    }

    @GetMapping("/payslips/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER','EMPLOYEE')")
    public ResponseEntity<List<Payslip>> getEmployeePayslips(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.getPayslipsByEmployee(employeeId));
    }

    @GetMapping("/payslips/{payslipId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER','EMPLOYEE')")
    public ResponseEntity<Payslip> getPayslip(@PathVariable UUID payslipId) {
        return ResponseEntity.ok(service.getPayslip(payslipId));
    }

    @GetMapping("/audit-logs/run/{payrollRunId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollAuditLog>> getAuditLogsByRun(@PathVariable UUID payrollRunId) {
        return ResponseEntity.ok(service.getAuditLogs(payrollRunId));
    }

    @GetMapping("/audit-logs/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollAuditLog>> getAuditLogsByEmployee(
            @PathVariable UUID employeeId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(service.getAuditLogsByEmployee(employeeId, month, year));
    }
}
