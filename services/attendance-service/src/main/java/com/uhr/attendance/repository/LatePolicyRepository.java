package com.uhr.attendance.repository;

import com.uhr.attendance.entity.LatePolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface LatePolicyRepository extends JpaRepository<LatePolicy, UUID> {
    List<LatePolicy> findByIsActiveTrue();
    List<LatePolicy> findByCompanyId(UUID companyId);
}
