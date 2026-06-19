package com.uhr.employee.repository;

import com.uhr.employee.entity.ProfileUpdateRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ProfileUpdateRequestRepository extends JpaRepository<ProfileUpdateRequest, UUID> {
    List<ProfileUpdateRequest> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);
    List<ProfileUpdateRequest> findByApproverIdAndStatus(UUID approverId, String status);
    List<ProfileUpdateRequest> findByStatus(String status);
}
