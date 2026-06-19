package com.uhr.analytics.controller;

import com.uhr.analytics.entity.ReportRun;
import com.uhr.analytics.entity.ReportTemplate;
import com.uhr.analytics.entity.ScheduledReport;
import com.uhr.analytics.service.AdvancedReportingService;
import com.uhr.analytics.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService service;
    private final AdvancedReportingService advancedService;

    @GetMapping("/definitions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Map<String, Object>>> definitions() {
        return ResponseEntity.ok(service.listReportDefinitions());
    }

    @GetMapping("/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<Map<String, Object>> employees() {
        return ResponseEntity.ok(service.employeeReport());
    }

    @GetMapping("/leave")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<Map<String, Object>> leave(@RequestParam(required = false) Integer year) {
        Map<String, Object> report = service.leaveReport();
        if (year != null) report.put("year", year);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<Map<String, Object>> attendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.attendanceReport());
    }

    @GetMapping("/audit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','AUDITOR')")
    public ResponseEntity<Map<String, Object>> audit() {
        return ResponseEntity.ok(service.auditReport());
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<Map<String, Object>> summary(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Map<String, Object> out = new java.util.LinkedHashMap<>();
        out.put("headcount", service.headcountSummary());
        out.put("leave", service.leaveSummary(year));
        LocalDate f = from != null ? from : LocalDate.now().withDayOfMonth(1);
        LocalDate t = to != null ? to : LocalDate.now();
        out.put("attendance", service.attendanceSummary(f, t));
        out.put("audit", service.auditSummary());
        out.put("generatedAt", LocalDate.now().toString());
        return ResponseEntity.ok(out);
    }

    // ─── Report Templates ──────────────────────────────────────────
    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<ReportTemplate>> listTemplates(@RequestParam UUID companyId) {
        return ResponseEntity.ok(advancedService.listTemplates(companyId));
    }

    @GetMapping("/templates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ReportTemplate> getTemplate(@PathVariable UUID id) {
        return ResponseEntity.ok(advancedService.getTemplate(id));
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ReportTemplate> createTemplate(@RequestBody ReportTemplate template) {
        return ResponseEntity.status(HttpStatus.CREATED).body(advancedService.createTemplate(template));
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ReportTemplate> updateTemplate(@PathVariable UUID id, @RequestBody ReportTemplate template) {
        return ResponseEntity.ok(advancedService.updateTemplate(id, template));
    }

    @DeleteMapping("/templates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deleteTemplate(@PathVariable UUID id) {
        advancedService.deleteTemplate(id);
        return ResponseEntity.noContent().build();
    }

    // ─── Run Report ────────────────────────────────────────────────
    @PostMapping("/templates/{id}/run")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ReportRun> runReport(
        @PathVariable UUID id,
        @RequestParam UUID companyId,
        @RequestParam(required = false, defaultValue = "CSV") String format) {
        return ResponseEntity.ok(advancedService.runReport(id, companyId, null, format));
    }

    // ─── Export CSV/PDF ────────────────────────────────────────────
    @GetMapping("/export/csv")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<String> exportCsv(
        @RequestParam UUID companyId,
        @RequestParam(defaultValue = "employee") String dataSource,
        @RequestParam(required = false) String filters,
        @RequestParam(required = false) String columns) {
        String csv = advancedService.exportCsv(companyId, dataSource, filters, columns);
        return ResponseEntity.ok()
            .header("Content-Type", "text/csv")
            .header("Content-Disposition", "attachment; filename=" + dataSource + "_report.csv")
            .body(csv);
    }

    @GetMapping("/export/pdf")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<String> exportPdf(
        @RequestParam UUID companyId,
        @RequestParam(defaultValue = "employee") String dataSource,
        @RequestParam(required = false) String filters,
        @RequestParam(required = false) String columns) {
        String pdf = advancedService.exportPdf(companyId, dataSource, filters, columns);
        return ResponseEntity.ok()
            .header("Content-Type", "application/pdf")
            .header("Content-Disposition", "attachment; filename=" + dataSource + "_report.pdf")
            .body(pdf);
    }

    // ─── Scheduled Reports ─────────────────────────────────────────
    @GetMapping("/scheduled")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<ScheduledReport>> listScheduled(@RequestParam UUID companyId) {
        return ResponseEntity.ok(advancedService.listScheduled(companyId));
    }

    @GetMapping("/scheduled/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ScheduledReport> getScheduled(@PathVariable UUID id) {
        return ResponseEntity.ok(advancedService.getScheduled(id));
    }

    @PostMapping("/scheduled")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ScheduledReport> createScheduled(@RequestBody ScheduledReport schedule) {
        return ResponseEntity.status(HttpStatus.CREATED).body(advancedService.createScheduled(schedule));
    }

    @PutMapping("/scheduled/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<ScheduledReport> updateScheduled(@PathVariable UUID id, @RequestBody ScheduledReport schedule) {
        return ResponseEntity.ok(advancedService.updateScheduled(id, schedule));
    }

    @DeleteMapping("/scheduled/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deleteScheduled(@PathVariable UUID id) {
        advancedService.deleteScheduled(id);
        return ResponseEntity.noContent().build();
    }

    // ─── Report Runs History ───────────────────────────────────────
    @GetMapping("/runs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<ReportRun>> listRuns(@RequestParam UUID companyId) {
        return ResponseEntity.ok(advancedService.listRuns(companyId));
    }

    @GetMapping("/templates/{id}/runs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<ReportRun>> listRunsByTemplate(@PathVariable UUID id) {
        return ResponseEntity.ok(advancedService.listRunsByTemplate(id));
    }
}
