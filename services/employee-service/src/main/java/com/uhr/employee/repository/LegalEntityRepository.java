package com.uhr.employee.repository;

import com.uhr.employee.entity.LegalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LegalEntityRepository
        extends JpaRepository<LegalEntity, UUID> {
    List<LegalEntity> findAllByCompanyId(UUID companyId);
    List<LegalEntity> findAllByCompanyIdAndIsActiveTrue(UUID companyId);
}
