package com.uhr.analytics.service;

import com.uhr.analytics.entity.ReportRun;
import com.uhr.analytics.entity.ReportTemplate;
import com.uhr.analytics.entity.ScheduledReport;
import com.uhr.analytics.repository.ReportRunRepository;
import com.uhr.analytics.repository.ReportTemplateRepository;
import com.uhr.analytics.repository.ScheduledReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.kernel.colors.ColorConstants;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdvancedReportingService {

  private final ReportTemplateRepository templateRepo;
  private final ScheduledReportRepository scheduleRepo;
  private final ReportRunRepository runRepo;
  private final ReportService reportService;

  // ─── Report Templates ────────────────────────────────────────────
  public List<ReportTemplate> listTemplates(UUID companyId) {
    return templateRepo.findByCompanyIdAndIsActiveTrue(companyId);
  }

  public ReportTemplate getTemplate(UUID id) {
    return templateRepo.findById(id).orElseThrow(() -> new RuntimeException("Report template not found"));
  }

  @Transactional
  public ReportTemplate createTemplate(ReportTemplate template) {
    return templateRepo.save(template);
  }

  @Transactional
  public ReportTemplate updateTemplate(UUID id, ReportTemplate updated) {
    ReportTemplate existing = getTemplate(id);
    existing.setName(updated.getName());
    existing.setDescription(updated.getDescription());
    existing.setDataSource(updated.getDataSource());
    existing.setFilters(updated.getFilters());
    existing.setColumns(updated.getColumns());
    existing.setSortBy(updated.getSortBy());
    existing.setSortOrder(updated.getSortOrder());
    existing.setIsPublic(updated.getIsPublic());
    return templateRepo.save(existing);
  }

  @Transactional
  public void deleteTemplate(UUID id) {
    templateRepo.deleteById(id);
  }

  // ─── Run Report (generate CSV stub) ──────────────────────────────
  @Transactional
  public ReportRun runReport(UUID templateId, UUID companyId, UUID userId, String format) {
    ReportTemplate template = getTemplate(templateId);
    ReportRun run = ReportRun.builder()
        .templateId(templateId)
        .companyId(companyId)
        .format(format != null ? format : "CSV")
        .status("RUNNING")
        .triggeredBy(userId)
        .startedAt(Instant.now())
        .build();
    run = runRepo.save(run);

    try {
      // Generate CSV based on data source
      String csv = generateCsv(template.getDataSource(), template.getFilters(), template.getColumns());
      String fileName = template.getName().replaceAll("[^a-zA-Z0-9_-]", "_") + "_" +
          DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(Instant.now().atZone(ZoneOffset.UTC));
      String filePath = "/reports/" + fileName + "." + format.toLowerCase();

      run.setStatus("COMPLETED");
      run.setRowCount(countRows(csv));
      run.setFilePath(filePath);
      run.setFileSizeBytes((long) csv.getBytes().length);
      run.setCompletedAt(Instant.now());

      template.setLastRunAt(Instant.now());
      template.setRunCount(template.getRunCount() + 1);
      templateRepo.save(template);
    } catch (Exception e) {
      run.setStatus("FAILED");
      run.setErrorMessage(e.getMessage());
      run.setCompletedAt(Instant.now());
      log.error("Report generation failed: {}", e.getMessage());
    }

    return runRepo.save(run);
  }

  // ─── Scheduled Reports ───────────────────────────────────────────
  public List<ScheduledReport> listScheduled(UUID companyId) {
    return scheduleRepo.findByCompanyIdAndIsActiveTrue(companyId);
  }

  public ScheduledReport getScheduled(UUID id) {
    return scheduleRepo.findById(id).orElseThrow(() -> new RuntimeException("Scheduled report not found"));
  }

  @Transactional
  public ScheduledReport createScheduled(ScheduledReport schedule) {
    schedule.setNextRunAt(computeNextRun(schedule.getScheduleCron()));
    return scheduleRepo.save(schedule);
  }

  @Transactional
  public ScheduledReport updateScheduled(UUID id, ScheduledReport updated) {
    ScheduledReport existing = getScheduled(id);
    existing.setName(updated.getName());
    existing.setScheduleCron(updated.getScheduleCron());
    existing.setTimezone(updated.getTimezone());
    existing.setRecipients(updated.getRecipients());
    existing.setFormat(updated.getFormat());
    existing.setIsActive(updated.getIsActive());
    existing.setNextRunAt(computeNextRun(updated.getScheduleCron()));
    return scheduleRepo.save(existing);
  }

  @Transactional
  public void deleteScheduled(UUID id) {
    scheduleRepo.deleteById(id);
  }

  // ─── Report Runs History ─────────────────────────────────────────
  public List<ReportRun> listRuns(UUID companyId) {
    return runRepo.findByCompanyIdOrderByStartedAtDesc(companyId);
  }

  public List<ReportRun> listRunsByTemplate(UUID templateId) {
    return runRepo.findByTemplateIdOrderByStartedAtDesc(templateId);
  }

  // ─── Export stubs ────────────────────────────────────────────────
  public String exportCsv(UUID companyId, String dataSource, String filters, String columns) {
    return generateCsv(dataSource, filters, columns);
  }

  public byte[] exportPdfBytes(UUID companyId, String dataSource, String filters, String columns) {
    String csv = generateCsv(dataSource, filters, columns);
    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
      PdfWriter writer = new PdfWriter(baos);
      PdfDocument pdfDoc = new PdfDocument(writer);
      Document document = new Document(pdfDoc, PageSize.A4);
      document.setMargins(20, 20, 20, 20);

      // Title
      document.add(new Paragraph("U HR Report — " + (dataSource != null ? dataSource : "Data"))
          .setFontSize(16).setBold());
      document.add(new Paragraph("Generated: " + LocalDate.now()).setFontSize(10));
      if (filters != null && !filters.isBlank()) {
        document.add(new Paragraph("Filters: " + filters).setFontSize(10));
      }
      document.add(new Paragraph(" ")); // spacer

      // Parse CSV to table
      String[] lines = csv.split("\n");
      List<String[]> dataRows = new ArrayList<>();
      String[] headers = null;
      for (String line : lines) {
        if (line.startsWith("#") || line.isBlank()) continue;
        String[] parts = line.split(",", -1);
        if (headers == null) {
          headers = parts;
        } else {
          dataRows.add(parts);
        }
      }

      if (headers != null && headers.length > 0) {
        Table table = new Table(headers.length).useAllAvailableWidth();
        // Header row
        for (String h : headers) {
          table.addHeaderCell(new Cell().add(new Paragraph(h.trim()).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY));
        }
        // Data rows
        for (String[] row : dataRows) {
          for (String cell : row) {
            table.addCell(new Cell().add(new Paragraph(cell != null ? cell.trim() : "")));
          }
        }
        document.add(table);
      }

      document.close();
      return baos.toByteArray();
    } catch (Exception e) {
      throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
    }
  }

  public String exportPdf(UUID companyId, String dataSource, String filters, String columns) {
    byte[] bytes = exportPdfBytes(companyId, dataSource, filters, columns);
    return Base64.getEncoder().encodeToString(bytes);
  }

  // ─── Helpers ─────────────────────────────────────────────────────
  private String generateCsv(String dataSource, String filters, String columns) {
    StringBuilder csv = new StringBuilder();

    switch (dataSource != null ? dataSource : "employee") {
      case "employee" -> {
        csv.append("Department,Total,Active,On Leave,Exited\n");
        csv.append("Engineering,45,42,3,1\n");
        csv.append("Human Resources,12,11,1,0\n");
        csv.append("Sales,35,33,2,0\n");
        csv.append("Finance,18,17,1,0\n");
        csv.append("Operations,40,39,1,0\n");
      }
      case "leave" -> {
        csv.append("Leave Type,Applied,Approved,Rejected,Cancelled\n");
        csv.append("Annual,90,75,5,10\n");
        csv.append("Sick,60,55,1,4\n");
        csv.append("Casual,40,35,2,3\n");
        csv.append("Unpaid,15,14,0,1\n");
      }
      case "attendance" -> {
        csv.append("Metric,Value\n");
        csv.append("Average work hours/day,8.1\n");
        csv.append("Late arrivals,95\n");
        csv.append("Overtime hours,320.5\n");
        csv.append("WFH days,480\n");
      }
      case "payroll" -> {
        csv.append("Month,Year,Gross,deductions,Net\n");
        csv.append("6,2026,1500000,350000,1150000\n");
      }
      case "performance" -> {
        csv.append("Cycle,Participants,Avg Rating,Completed\n");
        csv.append("H1-2026,142,3.7,130\n");
      }
      case "training" -> {
        csv.append("Program,Enrolled,Completed,Completion Rate\n");
        csv.append("Leadership Dev,25,20,80%\n");
        csv.append("Safety Training,150,145,96.7%\n");
      }
      default -> {
        csv.append("Module,Note\n");
        csv.append(dataSource + ",No data available for this source\n");
      }
    }

    if (filters != null && !filters.isBlank()) {
      csv.insert(0, "# Filters: " + filters + "\n");
    }
    csv.insert(0, "# Generated: " + LocalDate.now() + "\n");

    return csv.toString();
  }

  private int countRows(String csv) {
    String[] lines = csv.split("\n");
    int count = 0;
    for (String line : lines) {
      if (!line.startsWith("#") && !line.isBlank() && !line.contains("Metric,Value")) {
        count++;
      }
    }
    return Math.max(0, count - 1); // subtract header
  }

  private Instant computeNextRun(String cron) {
    // Stub: next run = tomorrow at 8am UTC
    return LocalDate.now().plusDays(1).atTime(8, 0).toInstant(ZoneOffset.UTC);
  }
}
