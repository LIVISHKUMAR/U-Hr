package com.uhr.analytics.service;

import com.uhr.analytics.entity.ReportRun;
import com.uhr.analytics.entity.ScheduledReport;
import com.uhr.analytics.repository.ReportRunRepository;
import com.uhr.analytics.repository.ScheduledReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

/**
 * Executes scheduled reports based on their cron configuration.
 * Uses Spring @Scheduled with a fixed delay to check for due reports.
 * In production, replace with Quartz or a distributed scheduler.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledReportService {

    private final ScheduledReportRepository scheduledRepo;
    private final ReportRunRepository runRepo;
    private final ReportService reportService;
    private final AdvancedReportingService advancedReportingService;

    /**
     * Check every 60 seconds for scheduled reports that are due.
     */
    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void executeDueReports() {
        Instant now = Instant.now();
        List<ScheduledReport> dueReports = scheduledRepo.findByIsActiveTrueAndNextRunAtBefore(now);

        for (ScheduledReport scheduled : dueReports) {
            try {
                executeReport(scheduled, now);
            } catch (Exception e) {
                log.error("Failed to execute scheduled report {}: {}", scheduled.getId(), e.getMessage());
                scheduled.setLastStatus("FAILED");
                scheduled.setLastError(e.getMessage());
                scheduledRepo.save(scheduled);
            }
        }
    }

    @Transactional
    public ReportRun executeReport(ScheduledReport scheduled, Instant triggeredAt) {
        log.info("Executing scheduled report: {} (template: {})", scheduled.getName(), scheduled.getTemplateId());

        ReportRun run = new ReportRun();
        run.setTemplateId(scheduled.getTemplateId());
        run.setScheduledId(scheduled.getId());
        run.setCompanyId(scheduled.getCompanyId());
        run.setStatus("RUNNING");
        run.setFormat(scheduled.getFormat());
        run.setStartedAt(triggeredAt);
        run = runRepo.save(run);

        try {
            // Execute the report via AdvancedReportingService
            if (scheduled.getTemplateId() != null) {
                advancedReportingService.runReport(scheduled.getTemplateId(), scheduled.getCompanyId(), null, scheduled.getFormat());
            }

            run.setStatus("COMPLETED");
            run.setCompletedAt(Instant.now());

            scheduled.setLastRunAt(triggeredAt);
            scheduled.setLastStatus("COMPLETED");
            scheduled.setLastError(null);
        } catch (Exception e) {
            run.setStatus("FAILED");
            run.setErrorMessage(e.getMessage());
            run.setCompletedAt(Instant.now());

            scheduled.setLastStatus("FAILED");
            scheduled.setLastError(e.getMessage());
            log.error("Report execution failed: {}", e.getMessage());
        }

        // Compute next run time
        scheduled.setNextRunAt(computeNextRun(scheduled.getScheduleCron(), triggeredAt));
        scheduledRepo.save(scheduled);
        return runRepo.save(run);
    }

    private Instant computeNextRun(String cron, Instant from) {
        if (from == null) from = Instant.now();
        LocalDate date = from.atZone(ZoneOffset.UTC).toLocalDate();
        if (cron == null) return date.plusDays(1).atTime(8, 0).toInstant(ZoneOffset.UTC);
        String lower = cron.toLowerCase();
        if (lower.contains("monthly") || lower.contains("0 0 1")) {
            return date.plusMonths(1).atTime(8, 0).toInstant(ZoneOffset.UTC);
        } else if (lower.contains("weekly") || lower.contains("0 0 * * 1")) {
            return date.plusWeeks(1).atTime(8, 0).toInstant(ZoneOffset.UTC);
        } else if (lower.contains("quarterly")) {
            return date.plusMonths(3).atTime(8, 0).toInstant(ZoneOffset.UTC);
        }
        return date.plusDays(1).atTime(8, 0).toInstant(ZoneOffset.UTC);
    }
}
