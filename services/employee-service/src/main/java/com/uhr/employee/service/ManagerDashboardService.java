package com.uhr.employee.service;

import com.uhr.employee.entity.*;
import com.uhr.employee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManagerDashboardService {

    private final EmployeeRepository employeeRepo;
    private final ReportingLineRepository reportingLineRepo;

    /**
     * Builds a team-dashboard summary for a manager.
     *
     * MVP notes:
     * - Direct reports are derived from `reporting_lines` where lineType='PRIMARY'.
     * - Cross-service KPIs (pendingApprovals, onLeaveToday, lateToday,
     *   expiringDocuments30d, otAlerts) are returned as 0 placeholders.
     *   They will be enriched via RestTemplate calls in a later phase; the
     *   frontend already renders the count cards with fallback data.
     */
    public Map<String, Object> getTeamSummary(UUID managerEmployeeId) {
        List<ReportingLine> lines = reportingLineRepo.findActiveForManager(managerEmployeeId, LocalDate.now());
        List<UUID> reportIds = lines.stream()
            .filter(rl -> "PRIMARY".equalsIgnoreCase(rl.getLineType()))
            .map(ReportingLine::getEmployeeId)
            .toList();

        int active = 0;
        List<Map<String, Object>> team = new ArrayList<>();
        if (!reportIds.isEmpty()) {
            List<Employee> reports = employeeRepo.findAllById(reportIds);
            active = (int) reports.stream().filter(e -> "ACTIVE".equalsIgnoreCase(e.getEmploymentStatus())).count();
            for (Employee e : reports) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", e.getId());
                m.put("name", fullName(e));
                m.put("departmentId", e.getDepartmentId());
                m.put("locationId", e.getLocationId());
                m.put("status", e.getEmploymentStatus());
                m.put("joinedOn", e.getDateOfJoining());
                team.add(m);
            }
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("managerId", managerEmployeeId);
        out.put("teamSize", reportIds.size());
        out.put("activeHeadcount", active);
        out.put("pendingApprovals", 0);
        out.put("onLeaveToday", 0);
        out.put("lateToday", 0);
        out.put("expiringDocuments30d", 0);
        out.put("otAlerts", 0);
        out.put("team", team);
        out.put("generatedAt", new Date());
        return out;
    }

    public List<UUID> getDirectReportIds(UUID managerEmployeeId) {
        return reportingLineRepo.findActiveForManager(managerEmployeeId, LocalDate.now())
            .stream()
            .filter(rl -> "PRIMARY".equalsIgnoreCase(rl.getLineType()))
            .map(ReportingLine::getEmployeeId)
            .collect(Collectors.toList());
    }

    private String fullName(Employee e) {
        StringBuilder sb = new StringBuilder();
        if (e.getFirstName() != null) sb.append(e.getFirstName());
        if (e.getLastName() != null)  sb.append(' ').append(e.getLastName());
        return sb.toString().trim();
    }
}
