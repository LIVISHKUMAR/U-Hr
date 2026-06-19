package com.uhr.employee.repository;

import com.uhr.employee.entity.EntityCustomFieldValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntityCustomFieldValueRepository extends JpaRepository<EntityCustomFieldValue, UUID> {
    List<EntityCustomFieldValue> findByEntityId(UUID entityId);
    Optional<EntityCustomFieldValue> findByFieldIdAndEntityId(UUID fieldId, UUID entityId);
}
