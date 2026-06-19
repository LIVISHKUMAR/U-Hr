package com.uhr.employee.repository;

import com.uhr.employee.entity.DataRetentionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface DataRetentionLogRepository extends JpaRepository<DataRetentionLog, UUID> {
  List<DataRetentionLog> findByPolicyIdOrderByCreatedAtDesc(UUID policyId);
  List<DataRetentionLog> findByStatus(String status);
}
