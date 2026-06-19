package com.uhr.employee.repository;

import com.uhr.employee.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByCompanyIdAndStatus(UUID companyId, String status);

    List<Document> findByOwnerEmployeeIdAndStatus(UUID ownerEmployeeId, String status);

    List<Document> findByCompanyIdAndCategory(UUID companyId, String category);

    @Query("SELECT d FROM Document d WHERE d.status = 'ACTIVE' AND d.expiryDate IS NOT NULL AND d.expiryDate <= :cutoff")
    List<Document> findExpiringBefore(@Param("cutoff") LocalDate cutoff);
}
