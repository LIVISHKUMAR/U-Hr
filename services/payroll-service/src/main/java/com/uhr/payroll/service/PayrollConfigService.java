package com.uhr.payroll.service;

import com.uhr.payroll.entity.PayrollComponent;
import com.uhr.payroll.entity.PayrollConfig;
import com.uhr.payroll.entity.PayrollRule;
import com.uhr.payroll.repository.PayrollComponentRepository;
import com.uhr.payroll.repository.PayrollConfigRepository;
import com.uhr.payroll.repository.PayrollRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayrollConfigService {

    private final PayrollConfigRepository configRepository;
    private final PayrollComponentRepository componentRepository;
    private final PayrollRuleRepository ruleRepository;

    @Transactional
    public PayrollConfig createConfig(PayrollConfig config) {
        if (config.getIsActive() == null) config.setIsActive(false);
        if (config.getIsDraft() == null) config.setIsDraft(true);
        return configRepository.save(config);
    }

    public List<PayrollConfig> getConfigsByCompany(UUID companyId) {
        return configRepository.findByCompanyId(companyId);
    }

    public Optional<PayrollConfig> getActiveConfig(UUID companyId) {
        return configRepository.findByCompanyIdAndIsActiveTrue(companyId);
    }

    @Transactional
    public PayrollConfig updateConfig(UUID configId, PayrollConfig updated) {
        PayrollConfig existing = configRepository.findById(configId)
            .orElseThrow(() -> new RuntimeException("Payroll config not found: " + configId));
        
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getEffectiveFrom() != null) existing.setEffectiveFrom(updated.getEffectiveFrom());
        if (updated.getEffectiveTo() != null) existing.setEffectiveTo(updated.getEffectiveTo());
        if (updated.getIsDraft() != null) existing.setIsDraft(updated.getIsDraft());
        
        return configRepository.save(existing);
    }

    @Transactional
    public PayrollConfig activateConfig(UUID configId) {
        PayrollConfig config = configRepository.findById(configId)
            .orElseThrow(() -> new RuntimeException("Payroll config not found: " + configId));
        
        config.setIsActive(true);
        config.setIsDraft(false);
        
        List<PayrollConfig> otherActiveConfigs = configRepository.findByCompanyId(config.getCompanyId());
        for (PayrollConfig other : otherActiveConfigs) {
            if (!other.getId().equals(configId) && other.getIsActive()) {
                other.setIsActive(false);
                configRepository.save(other);
            }
        }
        
        return configRepository.save(config);
    }

    @Transactional
    public PayrollConfig deactivateConfig(UUID configId) {
        PayrollConfig config = configRepository.findById(configId)
            .orElseThrow(() -> new RuntimeException("Payroll config not found: " + configId));
        
        config.setIsActive(false);
        return configRepository.save(config);
    }

    @Transactional
    public PayrollConfig cloneConfig(UUID sourceConfigId, String newVersion) {
        PayrollConfig source = configRepository.findById(sourceConfigId)
            .orElseThrow(() -> new RuntimeException("Payroll config not found: " + sourceConfigId));
        
        PayrollConfig newConfig = new PayrollConfig();
        newConfig.setCompanyId(source.getCompanyId());
        newConfig.setConfigVersion(newVersion);
        newConfig.setDescription("Cloned from " + source.getConfigVersion());
        newConfig.setIsActive(false);
        newConfig.setIsDraft(true);
        newConfig.setEffectiveFrom(source.getEffectiveFrom());
        newConfig.setEffectiveTo(source.getEffectiveTo());
        
        PayrollConfig savedConfig = configRepository.save(newConfig);
        
        List<PayrollComponent> sourceComponents = componentRepository.findByConfigId(sourceConfigId);
        for (PayrollComponent sourceComponent : sourceComponents) {
            PayrollComponent newComponent = new PayrollComponent();
            newComponent.setConfigId(savedConfig.getId());
            newComponent.setCompanyId(sourceComponent.getCompanyId());
            newComponent.setComponentType(sourceComponent.getComponentType());
            newComponent.setCode(sourceComponent.getCode());
            newComponent.setName(sourceComponent.getName());
            newComponent.setDescription(sourceComponent.getDescription());
            newComponent.setCalculationType(sourceComponent.getCalculationType());
            newComponent.setFixedAmount(sourceComponent.getFixedAmount());
            newComponent.setPercentage(sourceComponent.getPercentage());
            newComponent.setFormula(sourceComponent.getFormula());
            newComponent.setIsTaxable(sourceComponent.getIsTaxable());
            newComponent.setIsStatutory(sourceComponent.getIsStatutory());
            newComponent.setDisplayOrder(sourceComponent.getDisplayOrder());
            newComponent.setIsActive(sourceComponent.getIsActive());
            componentRepository.save(newComponent);
        }
        
        List<PayrollRule> sourceRules = ruleRepository.findByConfigId(sourceConfigId);
        for (PayrollRule sourceRule : sourceRules) {
            PayrollRule newRule = new PayrollRule();
            newRule.setConfigId(savedConfig.getId());
            newRule.setCompanyId(sourceRule.getCompanyId());
            newRule.setRuleName(sourceRule.getRuleName());
            newRule.setDescription(sourceRule.getDescription());
            newRule.setRuleType(sourceRule.getRuleType());
            newRule.setCondition(sourceRule.getCondition());
            newRule.setAction(sourceRule.getAction());
            newRule.setPriority(sourceRule.getPriority());
            newRule.setIsActive(sourceRule.getIsActive());
            ruleRepository.save(newRule);
        }
        
        return savedConfig;
    }

    @Transactional
    public PayrollComponent addComponent(PayrollComponent component) {
        return componentRepository.save(component);
    }

    public List<PayrollComponent> getComponentsByConfig(UUID configId) {
        return componentRepository.findByConfigId(configId);
    }

    @Transactional
    public PayrollComponent updateComponent(UUID componentId, PayrollComponent updated) {
        PayrollComponent existing = componentRepository.findById(componentId)
            .orElseThrow(() -> new RuntimeException("Payroll component not found: " + componentId));
        
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getCalculationType() != null) existing.setCalculationType(updated.getCalculationType());
        if (updated.getFixedAmount() != null) existing.setFixedAmount(updated.getFixedAmount());
        if (updated.getPercentage() != null) existing.setPercentage(updated.getPercentage());
        if (updated.getFormula() != null) existing.setFormula(updated.getFormula());
        if (updated.getIsTaxable() != null) existing.setIsTaxable(updated.getIsTaxable());
        if (updated.getIsStatutory() != null) existing.setIsStatutory(updated.getIsStatutory());
        if (updated.getDisplayOrder() != null) existing.setDisplayOrder(updated.getDisplayOrder());
        if (updated.getIsActive() != null) existing.setIsActive(updated.getIsActive());
        
        return componentRepository.save(existing);
    }

    @Transactional
    public void deleteComponent(UUID componentId) {
        PayrollComponent component = componentRepository.findById(componentId)
            .orElseThrow(() -> new RuntimeException("Payroll component not found: " + componentId));
        component.setIsActive(false);
        componentRepository.save(component);
    }

    @Transactional
    public PayrollRule addRule(PayrollRule rule) {
        return ruleRepository.save(rule);
    }

    public List<PayrollRule> getRulesByConfig(UUID configId) {
        return ruleRepository.findByConfigId(configId);
    }

    @Transactional
    public PayrollRule updateRule(UUID ruleId, PayrollRule updated) {
        PayrollRule existing = ruleRepository.findById(ruleId)
            .orElseThrow(() -> new RuntimeException("Payroll rule not found: " + ruleId));
        
        if (updated.getRuleName() != null) existing.setRuleName(updated.getRuleName());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getRuleType() != null) existing.setRuleType(updated.getRuleType());
        if (updated.getCondition() != null) existing.setCondition(updated.getCondition());
        if (updated.getAction() != null) existing.setAction(updated.getAction());
        if (updated.getPriority() != null) existing.setPriority(updated.getPriority());
        if (updated.getIsActive() != null) existing.setIsActive(updated.getIsActive());
        
        return ruleRepository.save(existing);
    }

    @Transactional
    public void deleteRule(UUID ruleId) {
        PayrollRule rule = ruleRepository.findById(ruleId)
            .orElseThrow(() -> new RuntimeException("Payroll rule not found: " + ruleId));
        rule.setIsActive(false);
        ruleRepository.save(rule);
    }
}
