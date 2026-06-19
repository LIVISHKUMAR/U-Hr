package com.uhr.attendance.integration;

import com.uhr.attendance.entity.AttendanceRegularization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

/**
 * HTTP client to the approval-service. Failures are logged and swallowed
 * so that a downstream outage does not break the regularization flow.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ApprovalClient {

    private final RestTemplate restTemplate;

    @Value("${approval.service.url:http://approval-service/api/v1/approvals}")
    private String approvalBaseUrl;

    @Value("${feature.approval.integration:true}")
    private boolean integrationEnabled;

    public UUID submitRegularization(AttendanceRegularization reg, String authHeader) {
        if (!integrationEnabled) return null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (authHeader != null) headers.set("Authorization", authHeader);
            Map<String, Object> body = Map.of(
                    "workflowKey", "ATTENDANCE_REGULARIZATION",
                    "entityType", "ATTENDANCE_REGULARIZATION",
                    "entityId", reg.getId().toString(),
                    "summary", "Regularization request for " + reg.getAttendanceDate(),
                    "priority", "NORMAL"
            );
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            Map response = restTemplate.postForObject(approvalBaseUrl + "/submit", request, Map.class);
            if (response != null && response.get("id") != null) {
                return UUID.fromString(response.get("id").toString());
            }
        } catch (Exception e) {
            log.warn("Approval-service submit (regularization) failed: {}", e.getMessage());
        }
        return null;
    }

    public void recordDecision(UUID approvalRequestId, String decision, String comment, String authHeader) {
        if (!integrationEnabled || approvalRequestId == null) return;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (authHeader != null) headers.set("Authorization", authHeader);
            Map<String, Object> body = Map.of(
                    "decision", decision,
                    "comments", comment == null ? "" : comment,
                    "approverId", "SYSTEM",
                    "approverName", "attendance-service"
            );
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            restTemplate.postForObject(approvalBaseUrl + "/" + approvalRequestId + "/decide",
                    request, Map.class);
        } catch (Exception e) {
            log.warn("Approval-service decide failed for {}: {}", approvalRequestId, e.getMessage());
        }
    }
}
