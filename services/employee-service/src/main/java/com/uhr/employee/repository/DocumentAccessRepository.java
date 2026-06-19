package com.uhr.employee.repository;

import com.uhr.employee.entity.DocumentAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface DocumentAccessRepository extends JpaRepository<DocumentAccess, UUID> {
    List<DocumentAccess> findByDocumentId(UUID documentId);
    List<DocumentAccess> findByAccessorEmployeeId(UUID accessorEmployeeId);
    void deleteByDocumentIdAndAccessorEmployeeId(UUID documentId, UUID accessorEmployeeId);
}
