package com.uhr.leave.repository;

import com.uhr.leave.entity.LeavePolicyAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LeavePolicyAssignmentRepository extends JpaRepository<LeavePolicyAssignment, UUID> {

    @Query("""
        SELECT a FROM LeavePolicyAssignment a
        WHERE a.policyId = :policyId
          AND (a.effectiveFrom IS NULL OR a.effectiveFrom <= :asOf)
          AND (a.effectiveTo IS NULL OR a.effectiveTo >= :asOf)
        ORDER BY a.priority ASC
        """)
    List<LeavePolicyAssignment> findActiveForPolicy(@Param("policyId") UUID policyId,
                                                   @Param("asOf") LocalDate asOf);

    @Query("""
        SELECT a FROM LeavePolicyAssignment a
        WHERE (a.employeeId = :employeeId OR a.departmentId = :departmentId OR a.companyId = :companyId)
          AND (a.effectiveFrom IS NULL OR a.effectiveFrom <= :asOf)
          AND (a.effectiveTo IS NULL OR a.effectiveTo >= :asOf)
        ORDER BY a.priority ASC
        """)
    List<LeavePolicyAssignment> findApplicableFor(@Param("employeeId") UUID employeeId,
                                                  @Param("departmentId") UUID departmentId,
                                                  @Param("companyId") UUID companyId,
                                                  @Param("asOf") LocalDate asOf);
}
