package com.uhr.employee.service;

import com.uhr.employee.entity.DataRetentionLog;
import com.uhr.employee.entity.DataRetentionPolicy;
import com.uhr.employee.repository.DataRetentionLogRepository;
import com.uhr.employee.repository.DataRetentionPolicyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataRetentionService {

    private final DataRetentionPolicyRepository policyRepo;
    private final DataRetentionLogRepository logRepo;

    @Value("${feature.retention.purge:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    // ========== Policies ==========

    public List<DataRetentionPolicy> listPolicies(UUID companyId) {
        if (!enabled) return List.of();
        return policyRepo.findByCompanyIdAndIsActiveTrue(companyId);
    }

    public DataRetentionPolicy getPolicy(UUID id) {
        if (!enabled) throw new RuntimeException("Retention feature is disabled");
        return policyRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Retention policy not found"));
    }

    @Transactional
    public DataRetentionPolicy createPolicy(DataRetentionPolicy policy) {
        if (!enabled) throw new RuntimeException("Retention feature is disabled");
        policy.setStatus("ACTIVE");
        policy.setIsActive(true);
        return policyRepo.save(policy);
    }

    @Transactional
    public DataRetentionPolicy updatePolicy(UUID id, DataRetentionPolicy patch) {
        if (!enabled) throw new RuntimeException("Retention feature is disabled");
        DataRetentionPolicy existing = getPolicy(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getTableName() != null) existing.setTableName(patch.getTableName());
        if (patch.getRetentionDays() != null) existing.setRetentionDays(patch.getRetentionDays());
        if (patch.getAction() != null) existing.setAction(patch.getAction());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getDateColumn() != null) existing.setDateColumn(patch.getDateColumn());
        if (patch.getArchiveTable() != null) existing.setArchiveTable(patch.getArchiveTable());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(LocalDateTime.now());
        return policyRepo.save(existing);
    }

    // ========== Purge ==========

    @Transactional
    public List<DataRetentionLog> purgeExpiredData(UUID companyId) {
        if (!enabled) throw new RuntimeException("Retention feature is disabled");
        List<DataRetentionPolicy> policies = policyRepo.findByStatus("ACTIVE");
        List<DataRetentionLog> results = new java.util.ArrayList<>();

        for (DataRetentionPolicy policy : policies) {
            try {
                DataRetentionLog purgeLog = archiveData(policy);
                if (purgeLog != null) results.add(purgeLog);
            } catch (Exception e) {
                log.error("Purge failed for policy {}: {}", policy.getId(), e.getMessage());
                DataRetentionLog errorLog = new DataRetentionLog();
                errorLog.setPolicyId(policy.getId());
                errorLog.setTableName(policy.getTableName());
                errorLog.setAction("PURGE_FAILED");
                errorLog.setRecordsAffected(0L);
                errorLog.setDetails(e.getMessage());
                errorLog.setStatus("FAILED");
                logRepo.save(errorLog);
                results.add(errorLog);
            }
        }
        return results;
    }

    @Transactional
    public DataRetentionLog archiveData(DataRetentionPolicy policy) {
        if (!enabled) throw new RuntimeException("Retention feature is disabled");

        DataRetentionLog archiveLog = new DataRetentionLog();
        archiveLog.setPolicyId(policy.getId());
        archiveLog.setTableName(policy.getTableName());
        archiveLog.setAction(policy.getAction());

        try {
            LocalDateTime cutoff = LocalDateTime.now().minusDays(policy.getRetentionDays());
            archiveLog.setDetails("Cutoff date: " + cutoff.toString());
            archiveLog.setRecordsAffected(0L);
            archiveLog.setStatus("COMPLETED");

            policy.setLastPurgeAt(LocalDateTime.now());
            policy.setLastPurgeCount(0L);
            policyRepo.save(policy);

            return logRepo.save(archiveLog);
        } catch (Exception e) {
            archiveLog.setAction("ARCHIVE_FAILED");
            archiveLog.setDetails(e.getMessage());
            archiveLog.setStatus("FAILED");
            archiveLog.setRecordsAffected(0L);
            return logRepo.save(archiveLog);
        }
    }

    // ========== Logs ==========

    public List<DataRetentionLog> listLogs(UUID policyId) {
        if (!enabled) return List.of();
        return logRepo.findByPolicyIdOrderByCreatedAtDesc(policyId);
    }

    public List<DataRetentionLog> listAllLogs(UUID companyId) {
        if (!enabled) return List.of();
        return logRepo.findAll();
    }
}
