package com.uhr.employee.repository;

import com.uhr.employee.entity.EntityCustomFieldDef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntityCustomFieldDefRepository extends JpaRepository<EntityCustomFieldDef, UUID> {
    List<EntityCustomFieldDef> findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(String entityType);
    List<EntityCustomFieldDef> findByEntityTypeOrderByDisplayOrderAsc(String entityType);
    Optional<EntityCustomFieldDef> findByCompanyIdAndEntityTypeAndFieldKey(UUID companyId, String entityType, String fieldKey);
}
