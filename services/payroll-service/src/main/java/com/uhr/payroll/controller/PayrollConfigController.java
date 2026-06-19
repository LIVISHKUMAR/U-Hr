package com.uhr.payroll.controller;

import com.uhr.payroll.entity.PayrollComponent;
import com.uhr.payroll.entity.PayrollConfig;
import com.uhr.payroll.entity.PayrollRule;
import com.uhr.payroll.service.PayrollConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/config")
@RequiredArgsConstructor
public class PayrollConfigController {

    private final PayrollConfigService configService;

    @PostMapping("/companies/{companyId}/configs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollConfig> createConfig(
            @PathVariable UUID companyId,
            @RequestBody PayrollConfig config) {
        config.setCompanyId(companyId);
        return ResponseEntity.status(HttpStatus.CREATED).body(configService.createConfig(config));
    }

    @GetMapping("/companies/{companyId}/configs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollConfig>> getConfigs(@PathVariable UUID companyId) {
        return ResponseEntity.ok(configService.getConfigsByCompany(companyId));
    }

    @GetMapping("/companies/{companyId}/configs/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollConfig> getActiveConfig(@PathVariable UUID companyId) {
        return configService.getActiveConfig(companyId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/configs/{configId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollConfig> updateConfig(
            @PathVariable UUID configId,
            @RequestBody PayrollConfig config) {
        return ResponseEntity.ok(configService.updateConfig(configId, config));
    }

    @PostMapping("/configs/{configId}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollConfig> activateConfig(@PathVariable UUID configId) {
        return ResponseEntity.ok(configService.activateConfig(configId));
    }

    @PostMapping("/configs/{configId}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollConfig> deactivateConfig(@PathVariable UUID configId) {
        return ResponseEntity.ok(configService.deactivateConfig(configId));
    }

    @PostMapping("/configs/{configId}/clone")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollConfig> cloneConfig(
            @PathVariable UUID configId,
            @RequestParam String newVersion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(configService.cloneConfig(configId, newVersion));
    }

    @PostMapping("/configs/{configId}/components")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollComponent> addComponent(
            @PathVariable UUID configId,
            @RequestBody PayrollComponent component) {
        component.setConfigId(configId);
        return ResponseEntity.status(HttpStatus.CREATED).body(configService.addComponent(component));
    }

    @GetMapping("/configs/{configId}/components")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollComponent>> getComponents(@PathVariable UUID configId) {
        return ResponseEntity.ok(configService.getComponentsByConfig(configId));
    }

    @PutMapping("/components/{componentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollComponent> updateComponent(
            @PathVariable UUID componentId,
            @RequestBody PayrollComponent component) {
        return ResponseEntity.ok(configService.updateComponent(componentId, component));
    }

    @DeleteMapping("/components/{componentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<Void> deleteComponent(@PathVariable UUID componentId) {
        configService.deleteComponent(componentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/configs/{configId}/rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollRule> addRule(
            @PathVariable UUID configId,
            @RequestBody PayrollRule rule) {
        rule.setConfigId(configId);
        return ResponseEntity.status(HttpStatus.CREATED).body(configService.addRule(rule));
    }

    @GetMapping("/configs/{configId}/rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<PayrollRule>> getRules(@PathVariable UUID configId) {
        return ResponseEntity.ok(configService.getRulesByConfig(configId));
    }

    @PutMapping("/rules/{ruleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<PayrollRule> updateRule(
            @PathVariable UUID ruleId,
            @RequestBody PayrollRule rule) {
        return ResponseEntity.ok(configService.updateRule(ruleId, rule));
    }

    @DeleteMapping("/rules/{ruleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID ruleId) {
        configService.deleteRule(ruleId);
        return ResponseEntity.noContent().build();
    }
}
