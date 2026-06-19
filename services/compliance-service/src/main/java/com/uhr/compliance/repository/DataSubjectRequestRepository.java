package com.uhr.compliance.repository;

import com.uhr.compliance.entity.DataSubjectRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DataSubjectRequestRepository extends JpaRepository<DataSubjectRequest, UUID> {
    List<DataSubjectRequest> findBySubjectEmployeeIdOrderByCreatedAtDesc(UUID subjectEmployeeId);
    List<DataSubjectRequest> findByStatus(String status);
}
