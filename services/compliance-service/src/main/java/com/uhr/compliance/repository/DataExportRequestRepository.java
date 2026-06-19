package com.uhr.compliance.repository;

import com.uhr.compliance.entity.DataExportRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DataExportRequestRepository extends JpaRepository<DataExportRequest, UUID> {
    List<DataExportRequest> findByRequestedByOrderByRequestedAtDesc(UUID requestedBy);
    List<DataExportRequest> findBySubjectEmployeeIdOrderByRequestedAtDesc(UUID subjectEmployeeId);
    List<DataExportRequest> findByApproverIdAndStatus(UUID approverId, String status);
    List<DataExportRequest> findByStatus(String status);
}
