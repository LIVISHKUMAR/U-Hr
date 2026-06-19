package com.uhr.separation.repository;

import com.uhr.separation.entity.FinalSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FinalSettlementRepository extends JpaRepository<FinalSettlement, UUID> {
    List<FinalSettlement> findBySeparationId(UUID separationId);
    List<FinalSettlement> findByEmployeeId(UUID employeeId);
    List<FinalSettlement> findByCompanyId(UUID companyId);
    List<FinalSettlement> findByStatus(String status);
}
