package com.uhr.attendance.repository;

import com.uhr.attendance.entity.OvertimeRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OvertimeRuleRepository extends JpaRepository<OvertimeRule, UUID> {
    List<OvertimeRule> findByIsActiveTrue();
    List<OvertimeRule> findByCompanyId(UUID companyId);
}
