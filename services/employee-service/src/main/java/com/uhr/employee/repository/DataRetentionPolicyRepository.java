package com.uhr.employee.repository;

import com.uhr.employee.entity.DataRetentionPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface DataRetentionPolicyRepository extends JpaRepository<DataRetentionPolicy, UUID> {
  List<DataRetentionPolicy> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<DataRetentionPolicy> findByStatus(String status);
}
