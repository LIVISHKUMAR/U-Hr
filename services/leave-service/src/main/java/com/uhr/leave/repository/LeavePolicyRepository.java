package com.uhr.leave.repository;

import com.uhr.leave.entity.LeavePolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeavePolicyRepository extends JpaRepository<LeavePolicy, UUID> {
    List<LeavePolicy> findByLeaveTypeId(UUID leaveTypeId);
    List<LeavePolicy> findByCompanyId(UUID companyId);
    List<LeavePolicy> findByIsActiveTrue();
}
