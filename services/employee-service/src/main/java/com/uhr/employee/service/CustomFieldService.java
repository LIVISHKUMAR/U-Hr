package com.uhr.employee.service;

import com.uhr.employee.entity.EntityCustomFieldDef;
import com.uhr.employee.entity.EntityCustomFieldValue;
import com.uhr.employee.repository.EntityCustomFieldDefRepository;
import com.uhr.employee.repository.EntityCustomFieldValueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Phase 2.0: tenant-defined custom fields. Allows HR to add new attributes
 * to any entity (employee, leave, asset, etc.) without a code change.
 *
 * Gated by {@code feature.custom_fields} (default true).
 */
@Service
@RequiredArgsConstructor
public class CustomFieldService {

    private final EntityCustomFieldDefRepository defRepo;
    private final EntityCustomFieldValueRepository valueRepo;

    @Value("${feature.custom_fields:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    // ---------- Definitions ----------
    public List<EntityCustomFieldDef> listDefinitions(String entityType, boolean activeOnly) {
        if (!enabled) return List.of();
        return activeOnly
                ? defRepo.findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(entityType)
                : defRepo.findByEntityTypeOrderByDisplayOrderAsc(entityType);
    }

    @Transactional
    public EntityCustomFieldDef createDefinition(EntityCustomFieldDef def) {
        if (!enabled) throw new RuntimeException("Custom fields feature is disabled");
        return defRepo.save(def);
    }

    @Transactional
    public EntityCustomFieldDef updateDefinition(UUID id, EntityCustomFieldDef patch) {
        EntityCustomFieldDef existing = defRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Field definition not found"));
        existing.setLabel(patch.getLabel());
        existing.setDescription(patch.getDescription());
        existing.setDataType(patch.getDataType());
        existing.setSelectOptions(patch.getSelectOptions());
        existing.setIsRequired(patch.getIsRequired());
        existing.setIsSearchable(patch.getIsSearchable());
        existing.setDisplayOrder(patch.getDisplayOrder());
        existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(java.time.LocalDateTime.now());
        return defRepo.save(existing);
    }

    @Transactional
    public void deleteDefinition(UUID id) {
        defRepo.deleteById(id);
    }

    // ---------- Values ----------
    public List<EntityCustomFieldValue> valuesFor(UUID entityId) {
        if (!enabled) return List.of();
        return valueRepo.findByEntityId(entityId);
    }

    public Map<String, Object> valuesAsMap(UUID entityId) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (EntityCustomFieldValue v : valuesFor(entityId)) {
            defRepo.findById(v.getFieldId()).ifPresent(def -> {
                out.put(def.getFieldKey(), extractValue(v, def.getDataType()));
            });
        }
        return out;
    }

    @Transactional
    public EntityCustomFieldValue setValue(UUID fieldId, UUID entityId, Object rawValue) {
        if (!enabled) throw new RuntimeException("Custom fields feature is disabled");
        EntityCustomFieldDef def = defRepo.findById(fieldId)
                .orElseThrow(() -> new RuntimeException("Field definition not found"));
        EntityCustomFieldValue v = valueRepo.findByFieldIdAndEntityId(fieldId, entityId)
                .orElseGet(() -> {
                    EntityCustomFieldValue n = new EntityCustomFieldValue();
                    n.setFieldId(fieldId);
                    n.setEntityId(entityId);
                    return n;
                });
        applyValue(v, def.getDataType(), rawValue);
        v.setUpdatedAt(java.time.LocalDateTime.now());
        return valueRepo.save(v);
    }

  @Transactional
  public void setBulkValues(UUID entityId, Map<String, Object> values) {
    if (!enabled || values == null) return;
    for (Map.Entry<String, Object> e : values.entrySet()) {
      defRepo.findByCompanyIdAndEntityTypeAndFieldKey(null, "EMPLOYEE", e.getKey())
              .ifPresent(def -> setValue(def.getId(), entityId, e.getValue()));
    }
  }

    @Transactional
    public void deleteValue(UUID fieldId, UUID entityId) {
        valueRepo.findByFieldIdAndEntityId(fieldId, entityId)
                .ifPresent(valueRepo::delete);
    }

    private Object extractValue(EntityCustomFieldValue v, String type) {
        return switch (type) {
            case "TEXT" -> v.getValueText();
            case "NUMBER" -> v.getValueNumber();
            case "BOOLEAN" -> v.getValueBoolean();
            case "DATE" -> v.getValueDate();
            case "SELECT" -> v.getValueSelect();
            default -> null;
        };
    }

    private void applyValue(EntityCustomFieldValue v, String type, Object raw) {
        v.setValueText(null);
        v.setValueNumber(null);
        v.setValueBoolean(null);
        v.setValueDate(null);
        v.setValueSelect(null);
        if (raw == null) return;
        switch (type) {
            case "TEXT" -> v.setValueText(raw.toString());
            case "NUMBER" -> v.setValueNumber(new java.math.BigDecimal(raw.toString()));
            case "BOOLEAN" -> v.setValueBoolean(Boolean.valueOf(raw.toString()));
            case "DATE" -> v.setValueDate(java.time.LocalDate.parse(raw.toString()));
            case "SELECT" -> v.setValueSelect(raw.toString());
        }
    }
}
