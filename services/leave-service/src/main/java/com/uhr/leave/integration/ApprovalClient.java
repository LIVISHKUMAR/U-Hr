package com.uhr.leave.integration;

import com.uhr.leave.dto.LeaveApplicationRequest;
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
 * Thin HTTP client to the approval-service. Failures are logged and
 * swallowed so that a downstream outage does not break the leave flow;
 * the {@code feature.approval.integration} flag controls whether the
 * integration is attempted at all.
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

    public UUID submitForApproval(LeaveApplicationRequest req, String summary, String authHeader) {
        if (!integrationEnabled) {
            return null;
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (authHeader != null) headers.set("Authorization", authHeader);

            Map<String, Object> body = Map.of(
                    "workflowKey", "LEAVE_APPROVAL",
                    "entityType", "LEAVE_APPLICATION",
                    "entityId", req.employeeId().toString(),
                    "summary", summary,
                    "priority", "NORMAL"
            );
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            Map response = restTemplate.postForObject(approvalBaseUrl + "/submit", request, Map.class);
            if (response != null && response.get("id") != null) {
                return UUID.fromString(response.get("id").toString());
            }
        } catch (Exception e) {
            log.warn("Approval-service submit failed (will keep leave in PENDING): {}", e.getMessage());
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
                    "approverName", "leave-service"
            );
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            restTemplate.postForObject(
                    approvalBaseUrl + "/" + approvalRequestId + "/decide",
                    request, Map.class);
        } catch (Exception e) {
            log.warn("Approval-service decide failed for {}: {}", approvalRequestId, e.getMessage());
        }
    }
}
