package com.uhr.compliance.controller;

import com.uhr.compliance.entity.ComplianceEvent;
import com.uhr.compliance.repository.ComplianceEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/compliance/calendar")
@RequiredArgsConstructor
public class ComplianceCalendarController {

    private final ComplianceEventRepository repo;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','PAYROLL_MANAGER')")
    public ResponseEntity<List<ComplianceEvent>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','PAYROLL_MANAGER')")
    public ResponseEntity<List<ComplianceEvent>> getUpcoming(@RequestParam(defaultValue = "30") int days) {
        LocalDate today = LocalDate.now();
        LocalDate future = today.plusDays(days);
        return ResponseEntity.ok(repo.findByDueDateBetween(today, future));
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','PAYROLL_MANAGER')")
    public ResponseEntity<List<ComplianceEvent>> getOverdue() {
        return ResponseEntity.ok(repo.findByDueDateBetween(LocalDate.of(1900,1,1), LocalDate.now().minusDays(1)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ComplianceEvent> create(@RequestBody ComplianceEvent event) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(event));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<ComplianceEvent> update(@PathVariable UUID id, @RequestBody ComplianceEvent updated) {
        return repo.findById(id)
                .map(e -> {
                    e.setEventName(updated.getEventName());
                    e.setCategory(updated.getCategory());
                    e.setDescription(updated.getDescription());
                    e.setRegulation(updated.getRegulation());
                    e.setDueDate(updated.getDueDate());
                    e.setFrequency(updated.getFrequency());
                    e.setReminderDaysBefore(updated.getReminderDaysBefore());
                    e.setStatus(updated.getStatus());
                    e.setAssignedTo(updated.getAssignedTo());
                    e.setSeverity(updated.getSeverity());
                    e.setCompletionNotes(updated.getCompletionNotes());
                    e.setFilingLocation(updated.getFilingLocation());
                    return ResponseEntity.ok(repo.save(e));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','PAYROLL_MANAGER')")
    public ResponseEntity<ComplianceEvent> complete(@PathVariable UUID id, @RequestParam(required = false) String notes) {
        return repo.findById(id)
                .map(e -> {
                    e.setStatus("COMPLETED");
                    e.setCompletionDate(LocalDate.now());
                    e.setCompletionNotes(notes);
                    return ResponseEntity.ok(repo.save(e));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/seed-india-defaults")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, Object>> seedIndiaDefaults() {
        LocalDate now = LocalDate.now();
        List<ComplianceEvent> defaults = List.of(
            pfMonthly("PF Monthly Contribution - " + now.getMonth(), now.withDayOfMonth(15), "PF Admin"),
            esiMonthly("ESI Monthly Contribution - " + now.getMonth(), now.withDayOfMonth(21), "HR Admin"),
            tdsMonthly("TDS Monthly Deposit - " + now.getMonth(), now.withDayOfMonth(7), "Payroll Manager"),
            ptMonthly("Professional Tax - " + now.getMonth(), now.withDayOfMonth(30), "Payroll Manager"),
            poshAnnual("POSH Annual Report Filing", LocalDate.of(now.getYear(), 1, 31), "HR Manager"),
            gratuityAnnual("Gratuity Trust Annual Filing", LocalDate.of(now.getYear(), 12, 31), "Finance"),
            minimumWageReview("Minimum Wage Compliance Review", LocalDate.of(now.getYear(), 4, 1), "HR Manager"),
            form16Annual("Form 16 Generation & Distribution", LocalDate.of(now.getYear() + 1, 5, 31), "Payroll Manager"),
            factoryLicenseRenewal("Factory License Renewal", LocalDate.of(now.getYear() + 1, 3, 31), "Admin"),
            shopsLicenseRenewal("Shops & Establishment License Renewal", LocalDate.of(now.getYear() + 1, 12, 31), "Admin")
        );
        repo.saveAll(defaults);
        return ResponseEntity.ok(Map.of("seeded", defaults.size(), "message", "Indian compliance events seeded"));
    }

    private ComplianceEvent pfMonthly(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("PF"); e.setRegulation("EPF Act 1952");
        e.setDueDate(due); e.setFrequency("MONTHLY"); e.setAssignedTo(owner);
        e.setSeverity("HIGH"); e.setDescription("Generate ECR file and submit PF challan");
        e.setReminderDaysBefore(5);
        return e;
    }

    private ComplianceEvent esiMonthly(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("ESI"); e.setRegulation("ESI Act 1948");
        e.setDueDate(due); e.setFrequency("MONTHLY"); e.setAssignedTo(owner);
        e.setSeverity("HIGH"); e.setDescription("ESI challan payment and upload");
        e.setReminderDaysBefore(5);
        return e;
    }

    private ComplianceEvent tdsMonthly(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("TDS"); e.setRegulation("Income Tax Act 1961");
        e.setDueDate(due); e.setFrequency("MONTHLY"); e.setAssignedTo(owner);
        e.setSeverity("HIGH"); e.setDescription("Deposit TDS via challan 281");
        e.setReminderDaysBefore(3);
        return e;
    }

    private ComplianceEvent ptMonthly(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("PT"); e.setRegulation("State PT Acts");
        e.setDueDate(due); e.setFrequency("MONTHLY"); e.setAssignedTo(owner);
        e.setSeverity("MEDIUM"); e.setDescription("State-wise professional tax payment");
        e.setReminderDaysBefore(7);
        return e;
    }

    private ComplianceEvent poshAnnual(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("POSH"); e.setRegulation("POSH Act 2013");
        e.setDueDate(due); e.setFrequency("ANNUAL"); e.setAssignedTo(owner);
        e.setSeverity("HIGH"); e.setDescription("Annual report to district officer");
        e.setReminderDaysBefore(30);
        return e;
    }

    private ComplianceEvent gratuityAnnual(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("GRATUITY"); e.setRegulation("Payment of Gratuity Act 1972");
        e.setDueDate(due); e.setFrequency("ANNUAL"); e.setAssignedTo(owner);
        e.setSeverity("MEDIUM"); e.setDescription("Annual gratuity trust filing and actuarial valuation");
        e.setReminderDaysBefore(60);
        return e;
    }

    private ComplianceEvent minimumWageReview(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("MIN_WAGE"); e.setRegulation("Minimum Wages Act 1948");
        e.setDueDate(due); e.setFrequency("ANNUAL"); e.setAssignedTo(owner);
        e.setSeverity("MEDIUM"); e.setDescription("Review and update minimum wage compliance");
        e.setReminderDaysBefore(30);
        return e;
    }

    private ComplianceEvent form16Annual(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("FORM_16"); e.setRegulation("Income Tax Act 1961");
        e.setDueDate(due); e.setFrequency("ANNUAL"); e.setAssignedTo(owner);
        e.setSeverity("HIGH"); e.setDescription("Issue Form 16 to all employees");
        e.setReminderDaysBefore(45);
        return e;
    }

    private ComplianceEvent factoryLicenseRenewal(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("LICENSE"); e.setRegulation("Factories Act 1948");
        e.setDueDate(due); e.setFrequency("ANNUAL"); e.setAssignedTo(owner);
        e.setSeverity("MEDIUM"); e.setDescription("Renew factory license before expiry");
        e.setReminderDaysBefore(60);
        return e;
    }

    private ComplianceEvent shopsLicenseRenewal(String name, LocalDate due, String owner) {
        ComplianceEvent e = new ComplianceEvent();
        e.setEventName(name); e.setCategory("LICENSE"); e.setRegulation("Shops & Establishment Act");
        e.setDueDate(due); e.setFrequency("ANNUAL"); e.setAssignedTo(owner);
        e.setSeverity("MEDIUM"); e.setDescription("Renew shops & establishment registration");
        e.setReminderDaysBefore(60);
        return e;
    }
}
