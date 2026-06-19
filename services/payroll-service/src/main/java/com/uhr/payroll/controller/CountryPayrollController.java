package com.uhr.payroll.controller;

import com.uhr.payroll.entity.CountryPayrollProfile;
import com.uhr.payroll.entity.CountryPublicHoliday;
import com.uhr.payroll.entity.CountrySocialContribution;
import com.uhr.payroll.entity.CountryTaxRule;
import com.uhr.payroll.service.CountryPayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll/countries")
@RequiredArgsConstructor
public class CountryPayrollController {

    private final CountryPayrollService service;

    // ========== Profiles ==========

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<CountryPayrollProfile>> listProfiles(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.listProfiles(companyId));
    }

    @GetMapping("/{countryCode}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<CountryPayrollProfile> getProfile(
            @PathVariable String countryCode, @RequestParam UUID companyId) {
        return ResponseEntity.ok(service.getProfile(countryCode, companyId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountryPayrollProfile> createProfile(@RequestBody CountryPayrollProfile profile) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createProfile(profile));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountryPayrollProfile> updateProfile(
            @PathVariable UUID id, @RequestBody CountryPayrollProfile profile) {
        return ResponseEntity.ok(service.updateProfile(id, profile));
    }

    // ========== Tax Rules ==========

    @GetMapping("/{countryCode}/tax-rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<CountryTaxRule>> listTaxRules(
            @PathVariable String countryCode,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(service.listTaxRules(countryCode, year));
    }

    @PostMapping("/{countryCode}/tax-rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountryTaxRule> createTaxRule(@RequestBody CountryTaxRule rule) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTaxRule(rule));
    }

    @PutMapping("/tax-rules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountryTaxRule> updateTaxRule(
            @PathVariable UUID id, @RequestBody CountryTaxRule rule) {
        return ResponseEntity.ok(service.updateTaxRule(id, rule));
    }

    // ========== Social Contributions ==========

    @GetMapping("/{countryCode}/contributions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<CountrySocialContribution>> listContributions(
            @PathVariable String countryCode,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(service.listContributions(countryCode, year));
    }

    @PostMapping("/{countryCode}/contributions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountrySocialContribution> createContribution(
            @RequestBody CountrySocialContribution contribution) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createContribution(contribution));
    }

    @PutMapping("/contributions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountrySocialContribution> updateContribution(
            @PathVariable UUID id, @RequestBody CountrySocialContribution contribution) {
        return ResponseEntity.ok(service.updateContribution(id, contribution));
    }

    // ========== Holidays ==========

    @GetMapping("/{countryCode}/holidays")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<List<CountryPublicHoliday>> listHolidays(
            @PathVariable String countryCode,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(service.listHolidays(countryCode, year));
    }

    @PostMapping("/{countryCode}/holidays")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountryPublicHoliday> createHoliday(@RequestBody CountryPublicHoliday holiday) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createHoliday(holiday));
    }

    @PutMapping("/holidays/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<CountryPublicHoliday> updateHoliday(
            @PathVariable UUID id, @RequestBody CountryPublicHoliday holiday) {
        return ResponseEntity.ok(service.updateHoliday(id, holiday));
    }

    @DeleteMapping("/holidays/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PAYROLL_MANAGER')")
    public ResponseEntity<Void> deleteHoliday(@PathVariable UUID id) {
        service.deleteHoliday(id);
        return ResponseEntity.noContent().build();
    }
}
