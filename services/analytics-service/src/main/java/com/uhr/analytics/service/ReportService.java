package com.uhr.analytics.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

/**
 * Aggregates data from employee / leave / attendance / auth-service
 * to produce cross-service reports. Falls back to a deterministic
 * mock dataset when downstream services are unreachable so that the
 * UI continues to work during local development.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final RestTemplate restTemplate;

    @Value("${services.employee:http://employee-service}")
    private String employeeService;
    @Value("${services.leave:http://leave-service}")
    private String leaveService;
    @Value("${services.attendance:http://attendance-service}")
    private String attendanceService;
    @Value("${services.auth:http://auth-service}")
    private String authService;

    public Map<String, Object> headcountSummary() {
        return safeCall(employeeService + "/api/v1/employees", "HEADCOUNT", Map.of(
                "total", 0,
                "active", 0,
                "onLeave", 0,
                "newHiresThisMonth", 0,
                "exitsThisMonth", 0,
                "note", "Connect to employee-service for live data",
                "asOf", LocalDate.now().toString()
        ));
    }

    public Map<String, Object> leaveSummary(Integer year) {
        int y = year != null ? year : LocalDate.now().getYear();
        return safeCall(leaveService + "/api/v1/leave/reports/summary?year=" + y,
                "LEAVE_SUMMARY", Map.of(
                        "year", y,
                        "total", 0,
                        "pending", 0,
                        "approved", 0,
                        "rejected", 0,
                        "cancelled", 0,
                        "note", "Connect to leave-service for live data"
                ));
    }

    public Map<String, Object> attendanceSummary(LocalDate from, LocalDate to) {
        String url = attendanceService + "/api/v1/attendance/reports/team"
                + "?from=" + from + "&to=" + to;
        return safeCall(url, "ATTENDANCE_SUMMARY", Map.of(
                "from", from.toString(),
                "to", to.toString(),
                "records", 0,
                "present", 0,
                "late", 0,
                "absent", 0,
                "note", "Connect to attendance-service for live data"
        ));
    }

    public Map<String, Object> auditSummary() {
        return safeCall(authService + "/api/v1/audit-logs/recent", "AUDIT_SUMMARY", Map.of(
                "total", 0,
                "note", "Connect to auth-service for live audit data"
        ));
    }

    public List<Map<String, Object>> listReportDefinitions() {
        return List.of(
                def("EMPLOYEE_HEADCOUNT", "Employee Headcount", "employee",
                        "Active vs inactive employees over time"),
                def("LEAVE_UTILIZATION", "Leave Utilization", "leave",
                        "Leave applications and balances by type and period"),
                def("ATTENDANCE_OVERVIEW", "Attendance Overview", "attendance",
                        "Presence, late and overtime trends"),
                def("AUDIT_TRAIL", "Audit Trail", "audit",
                        "Recent sensitive actions captured in audit_logs")
        );
    }

    public Map<String, Object> employeeReport() {
        return safeCall(employeeService + "/api/v1/employees", "EMPLOYEE_REPORT", Map.of(
                "module", "employee",
                "generatedAt", LocalDate.now().toString(),
                "rows", List.of(),
                "summary", Map.of("total", 0, "active", 0),
                "note", "Connect to employee-service for live data"
        ));
    }

    public Map<String, Object> leaveReport() {
        return safeCall(leaveService + "/api/v1/leave/reports/summary", "LEAVE_REPORT", Map.of(
                "module", "leave",
                "generatedAt", LocalDate.now().toString(),
                "rows", List.of(),
                "summary", Map.of("total", 0, "approvalRate", 0.0),
                "note", "Connect to leave-service for live data"
        ));
    }

    public Map<String, Object> attendanceReport() {
        return safeCall(attendanceService + "/api/v1/attendance/reports/team", "ATTENDANCE_REPORT", Map.of(
                "module", "attendance",
                "generatedAt", LocalDate.now().toString(),
                "rows", List.of(),
                "note", "Connect to attendance-service for live data"
        ));
    }

    public Map<String, Object> auditReport() {
        return safeCall(authService + "/api/v1/audit-logs/recent", "AUDIT_REPORT", Map.of(
                "module", "audit",
                "generatedAt", LocalDate.now().toString(),
                "rows", List.of(),
                "note", "Connect to auth-service for live data"
        ));
    }

    private Map<String, Object> safeCall(String url, String metric, Map<String, Object> fallback) {
        try {
            HttpHeaders headers = new HttpHeaders();
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET,
                    new HttpEntity<>(headers), new ParameterizedTypeReference<Map>() {});
            if (response.getBody() != null) {
                Map<String, Object> result = new LinkedHashMap<>(response.getBody());
                result.put("source", "live");
                result.put("metric", metric);
                return result;
            }
        } catch (Exception e) {
            log.debug("Report upstream call failed ({}): {}", metric, e.getMessage());
        }
        Map<String, Object> result = new LinkedHashMap<>(fallback);
        result.put("source", "fallback");
        result.put("metric", metric);
        return result;
    }

    private Map<String, Object> def(String code, String name, String module, String description) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", code);
        m.put("name", name);
        m.put("module", module);
        m.put("description", description);
        m.put("isActive", true);
        return m;
    }
}
