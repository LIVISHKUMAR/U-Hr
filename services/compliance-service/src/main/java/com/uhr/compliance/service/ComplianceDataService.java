package com.uhr.compliance.service;

import com.uhr.compliance.entity.*;
import com.uhr.compliance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplianceDataService {

    private final DataExportRequestRepository exportRepo;
    private final DataSubjectRequestRepository dsrRepo;

    // ============ Data export requests ============
    public List<DataExportRequest> listAll(String status) {
        if (status != null) return exportRepo.findByStatus(status);
        return exportRepo.findAll();
    }
    public List<DataExportRequest> listMine(UUID requestedBy) { return exportRepo.findByRequestedByOrderByRequestedAtDesc(requestedBy); }
    public List<DataExportRequest> listForApprover(UUID approverId, String status) {
        if (status != null) return exportRepo.findByApproverIdAndStatus(approverId, status);
        return exportRepo.findByStatus("PENDING");
    }

    @Transactional
    public DataExportRequest submitExport(DataExportRequest r) {
        r.setStatus("PENDING");
        return exportRepo.save(r);
    }

    @Transactional
    public DataExportRequest approveExport(UUID id, UUID approverId, String comments) {
        DataExportRequest r = exportRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Export request not found"));
        r.setStatus("APPROVED");
        r.setApproverId(approverId);
        r.setApproverComments(comments);
        r.setDecidedAt(LocalDateTime.now());
        // Stub: schedule a 7-day export download link
        r.setStoragePath("local://exports/" + r.getId() + ".zip");
        r.setExpiresAt(LocalDateTime.now().plusDays(7));
        r.setStatus("COMPLETED");
        r.setCompletedAt(LocalDateTime.now());
        return exportRepo.save(r);
    }

    @Transactional
    public DataExportRequest rejectExport(UUID id, UUID approverId, String comments) {
        DataExportRequest r = exportRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Export request not found"));
        r.setStatus("REJECTED");
        r.setApproverId(approverId);
        r.setApproverComments(comments);
        r.setDecidedAt(LocalDateTime.now());
        return exportRepo.save(r);
    }

    // ============ DSR (data subject requests) ============
    public List<DataSubjectRequest> listDsr(String status) {
        if (status != null) return dsrRepo.findByStatus(status);
        return dsrRepo.findAll();
    }
    public List<DataSubjectRequest> listDsrForEmployee(UUID subjectId) { return dsrRepo.findBySubjectEmployeeIdOrderByCreatedAtDesc(subjectId); }

    @Transactional
    public DataSubjectRequest openDsr(DataSubjectRequest r) {
        r.setStatus("OPEN");
        return dsrRepo.save(r);
    }

    @Transactional
    public DataSubjectRequest updateDsrStatus(UUID id, String status, UUID actor, String notes) {
        DataSubjectRequest r = dsrRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("DSR not found"));
        r.setStatus(status);
        r.setFulfilledBy(actor);
        r.setNotes(notes);
        if ("FULFILLED".equals(status) || "REJECTED".equals(status)) {
            r.setFulfilledAt(LocalDateTime.now());
        }
        return dsrRepo.save(r);
    }
}
