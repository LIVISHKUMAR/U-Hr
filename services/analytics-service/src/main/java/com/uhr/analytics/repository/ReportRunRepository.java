package com.uhr.analytics.repository;

import com.uhr.analytics.entity.ReportRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ReportRunRepository extends JpaRepository<ReportRun, UUID> {
  List<ReportRun> findByCompanyIdOrderByStartedAtDesc(UUID companyId);
  List<ReportRun> findByTemplateIdOrderByStartedAtDesc(UUID templateId);
  List<ReportRun> findByStatus(String status);
}
