package com.uhr.analytics.repository;

import com.uhr.analytics.entity.ScheduledReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ScheduledReportRepository extends JpaRepository<ScheduledReport, UUID> {
  List<ScheduledReport> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<ScheduledReport> findByTemplateId(UUID templateId);
  List<ScheduledReport> findByIsActiveTrue();
  List<ScheduledReport> findByIsActiveTrueAndNextRunAtBefore(java.time.Instant now);
}
