package com.uhr.payroll.controller;

import com.uhr.payroll.entity.EmployeeOfTheMonth;
import com.uhr.payroll.service.EmployeeOfTheMonthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/eotm")
@RequiredArgsConstructor
public class EmployeeOfTheMonthController {

    private final EmployeeOfTheMonthService eotmService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<EmployeeOfTheMonth> selectEotm(@RequestBody EotmRequest request) {
        EmployeeOfTheMonth eotm = eotmService.selectEotm(
            request.companyId(),
            request.employeeId(),
            request.month(),
            request.year(),
            request.bonusType(),
            request.bonusAmount(),
            request.bonusPercentage(),
            request.isTaxable(),
            request.reason(),
            request.selectedBy()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(eotm);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<EmployeeOfTheMonth> getEotm(
            @RequestParam UUID companyId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return eotmService.getEotm(companyId, month, year)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<EmployeeOfTheMonth>> getEotmHistory(@RequestParam UUID companyId) {
        return ResponseEntity.ok(eotmService.getEotmHistory(companyId));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER','EMPLOYEE')")
    public ResponseEntity<EmployeeOfTheMonth> getEmployeeEotm(
            @PathVariable UUID employeeId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return eotmService.getEmployeeEotm(employeeId, month, year)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/revoke")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<EmployeeOfTheMonth> revokeEotm(@PathVariable UUID id) {
        return ResponseEntity.ok(eotmService.revokeEotm(id));
    }
}
