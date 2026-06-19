package com.uhr.analytics.service;

import com.uhr.analytics.entity.AiRecommendation;
import com.uhr.analytics.entity.AiRecommendationRule;
import com.uhr.analytics.repository.AiRecommendationRepository;
import com.uhr.analytics.repository.AiRecommendationRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiRecommendationService {

    private final AiRecommendationRuleRepository ruleRepo;
    private final AiRecommendationRepository recRepo;

    @Value("${feature.ai.recommendations:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    // ========== Rules ==========

    public List<AiRecommendationRule> listRules(UUID companyId) {
        if (!enabled) return List.of();
        return ruleRepo.findByCompanyId(companyId);
    }

    public AiRecommendationRule getRule(UUID id) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");
        return ruleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Rule not found"));
    }

    @Transactional
    public AiRecommendationRule createRule(AiRecommendationRule rule) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");
        rule.setIsActive(true);
        return ruleRepo.save(rule);
    }

    @Transactional
    public AiRecommendationRule updateRule(UUID id, AiRecommendationRule patch) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");
        AiRecommendationRule existing = getRule(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getRuleType() != null) existing.setRuleType(patch.getRuleType());
        if (patch.getConditions() != null) existing.setConditions(patch.getConditions());
        if (patch.getActions() != null) existing.setActions(patch.getActions());
        if (patch.getPriority() != null) existing.setPriority(patch.getPriority());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return ruleRepo.save(existing);
    }

    @Transactional
    public void deleteRule(UUID id) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");
        ruleRepo.deleteById(id);
    }

    // ========== Evaluate ==========

    @Transactional
    public List<AiRecommendation> evaluateRules(UUID companyId) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");

        List<AiRecommendationRule> activeRules = ruleRepo.findByCompanyIdAndIsActiveTrue(companyId);
        List<AiRecommendation> generated = new java.util.ArrayList<>();

        for (AiRecommendationRule rule : activeRules) {
            try {
                AiRecommendation rec = new AiRecommendation();
                rec.setCompanyId(companyId);
                rec.setRuleId(rule.getId());
                rec.setRecommendationType(rule.getRuleType());
                rec.setTitle("Recommendation from rule: " + rule.getName());
                rec.setDescription(rule.getDescription());
                rec.setStatus("PENDING");
                rec.setMetadata(rule.getConditions());
                generated.add(recRepo.save(rec));
            } catch (Exception e) {
                log.error("Failed to evaluate rule {}: {}", rule.getId(), e.getMessage());
            }
        }
        return generated;
    }

    // ========== Recommendations ==========

    public List<AiRecommendation> getRecommendations(UUID employeeId) {
        if (!enabled) return List.of();
        return recRepo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<AiRecommendation> getRecommendationsByStatus(UUID employeeId, String status) {
        if (!enabled) return List.of();
        return recRepo.findByEmployeeIdAndStatusOrderByCreatedAtDesc(employeeId, status);
    }

    @Transactional
    public AiRecommendation dismissRecommendation(UUID id) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");
        AiRecommendation rec = recRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));
        rec.setStatus("DISMISSED");
        rec.setDismissedAt(Instant.now());
        rec.setUpdatedAt(Instant.now());
        return recRepo.save(rec);
    }

    @Transactional
    public AiRecommendation acknowledgeRecommendation(UUID id) {
        if (!enabled) throw new RuntimeException("AI recommendation feature is disabled");
        AiRecommendation rec = recRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));
        rec.setStatus("ACKNOWLEDGED");
        rec.setAcknowledgedAt(Instant.now());
        rec.setUpdatedAt(Instant.now());
        return recRepo.save(rec);
    }
}
