package com.uhr.payroll.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uhr.payroll.entity.PayrollComponent;
import com.uhr.payroll.entity.PayrollRule;
import com.uhr.payroll.entity.SalaryStructure;
import com.uhr.payroll.repository.PayrollComponentRepository;
import com.uhr.payroll.repository.PayrollRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RuleEngineService {

    private final PayrollComponentRepository componentRepository;
    private final PayrollRuleRepository ruleRepository;
    private final ObjectMapper objectMapper;

    public Map<String, Double> calculatePayroll(UUID configId, SalaryStructure salary, Map<String, Double> inputValues) {
        Map<String, Double> results = new LinkedHashMap<>();
        List<PayrollComponent> components = componentRepository.findByConfigIdAndIsActiveTrue(configId);
        List<PayrollRule> rules = ruleRepository.findByConfigIdAndIsActiveTrueOrderByPriorityAsc(configId);

        Map<String, PayrollComponent> componentMap = new HashMap<>();
        for (PayrollComponent component : components) {
            componentMap.put(component.getCode(), component);
        }

        Map<String, Double> context = new HashMap<>(inputValues);
        context.put("basicSalary", nullToZero(salary.getBasicSalary()));

        for (PayrollComponent component : components) {
            double value = calculateComponent(component, context, rules, configId);
            results.put(component.getCode(), value);
            context.put(component.getCode(), value);
        }

        return results;
    }

    private double calculateComponent(PayrollComponent component, Map<String, Double> context,
                                      List<PayrollRule> rules, UUID configId) {
        PayrollRule applicableRule = findApplicableRule(component.getCode(), context, rules);
        
        if (applicableRule != null) {
            return applyRule(applicableRule, context, component);
        }

        return applyComponentCalculation(component, context);
    }

    private double applyComponentCalculation(PayrollComponent component, Map<String, Double> context) {
        switch (component.getCalculationType().toUpperCase()) {
            case "FIXED":
                return nullToZero(component.getFixedAmount());
            
            case "PERCENTAGE":
                String baseField = extractBaseFieldFromFormula(component.getFormula());
                double baseValue = context.getOrDefault(baseField, 0.0);
                return Math.round(baseValue * nullToZero(component.getPercentage()) / 100.0 * 100.0) / 100.0;
            
            case "FORMULA":
                return evaluateFormula(component.getFormula(), context);
            
            default:
                log.warn("Unknown calculation type: {}", component.getCalculationType());
                return 0;
        }
    }

    private double applyRule(PayrollRule rule, Map<String, Double> context, PayrollComponent component) {
        try {
            JsonNode actionNode = objectMapper.readTree(rule.getAction());
            String actionType = actionNode.get("type").asText();

            switch (actionType) {
                case "SET_COMPONENT":
                    String valueExpression = actionNode.get("value").asText();
                    return evaluateExpression(valueExpression, context);
                
                case "SET_FIXED":
                    return actionNode.get("amount").asDouble();
                
                case "SET_PERCENTAGE":
                    String base = actionNode.get("base").asText();
                    double baseVal = context.getOrDefault(base, 0.0);
                    double percentage = actionNode.get("percentage").asDouble();
                    return Math.round(baseVal * percentage / 100.0 * 100.0) / 100.0;
                
                case "OVERRIDE":
                    return actionNode.get("value").asDouble();
                
                default:
                    log.warn("Unknown action type: {}", actionType);
                    return applyComponentCalculation(component, context);
            }
        } catch (Exception e) {
            log.error("Error applying rule {}: {}", rule.getRuleName(), e.getMessage());
            return applyComponentCalculation(component, context);
        }
    }

    private PayrollRule findApplicableRule(String componentCode, Map<String, Double> context, List<PayrollRule> rules) {
        for (PayrollRule rule : rules) {
            if (isRuleApplicable(rule, componentCode, context)) {
                return rule;
            }
        }
        return null;
    }

    private boolean isRuleApplicable(PayrollRule rule, String componentCode, Map<String, Double> context) {
        try {
            JsonNode conditionNode = objectMapper.readTree(rule.getCondition());
            
            String targetComponent = conditionNode.get("component").asText();
            if (!targetComponent.equals(componentCode)) {
                return false;
            }

            String field = conditionNode.get("field").asText();
            String operator = conditionNode.get("operator").asText();
            double value = conditionNode.get("value").asDouble();

            double fieldValue = context.getOrDefault(field, 0.0);

            switch (operator) {
                case "EQ": return fieldValue == value;
                case "NEQ": return fieldValue != value;
                case "GT": return fieldValue > value;
                case "GTE": return fieldValue >= value;
                case "LT": return fieldValue < value;
                case "LTE": return fieldValue <= value;
                default:
                    log.warn("Unknown operator: {}", operator);
                    return false;
            }
        } catch (Exception e) {
            log.error("Error evaluating rule condition: {}", e.getMessage());
            return false;
        }
    }

    private double evaluateFormula(String formula, Map<String, Double> context) {
        if (formula == null || formula.isEmpty()) {
            return 0;
        }

        try {
            String resolvedFormula = formula;
            for (Map.Entry<String, Double> entry : context.entrySet()) {
                resolvedFormula = resolvedFormula.replace("{" + entry.getKey() + "}", 
                    String.valueOf(entry.getValue()));
            }

            return evaluateExpression(resolvedFormula, context);
        } catch (Exception e) {
            log.error("Error evaluating formula: {}", e.getMessage());
            return 0;
        }
    }

    private double evaluateExpression(String expression, Map<String, Double> context) {
        if (expression == null || expression.isEmpty()) {
            return 0;
        }

        try {
            String resolved = expression;
            for (Map.Entry<String, Double> entry : context.entrySet()) {
                resolved = resolved.replace("{" + entry.getKey() + "}", 
                    String.valueOf(entry.getValue()));
            }

            resolved = resolved.replaceAll("[^0-9+\\-*/().\\s]", "");
            
            if (resolved.trim().isEmpty()) {
                return 0;
            }

            return evaluateMathExpression(resolved.trim());
        } catch (Exception e) {
            log.error("Error evaluating expression '{}': {}", expression, e.getMessage());
            return 0;
        }
    }

    private double evaluateMathExpression(String expr) {
        expr = expr.replaceAll("\\s+", "");
        
        Stack<Double> values = new Stack<>();
        Stack<Character> ops = new Stack<>();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i++));
                }
                i--;
                values.push(Double.parseDouble(sb.toString()));
            } else if (c == '(') {
                ops.push(c);
            } else if (c == ')') {
                while (ops.peek() != '(') {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.pop();
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                while (!ops.isEmpty() && hasPrecedence(c, ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(c);
            }
        }

        while (!ops.isEmpty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        return values.pop();
    }

    private boolean hasPrecedence(char op1, char op2) {
        if (op2 == '(' || op2 == ')') return false;
        if ((op1 == '*' || op1 == '/') && (op2 == '+' || op2 == '-')) return false;
        return true;
    }

    private double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return b != 0 ? a / b : 0;
        }
        return 0;
    }

    private String extractBaseFieldFromFormula(String formula) {
        if (formula == null) return "basicSalary";
        
        if (formula.contains("{basicSalary}")) return "basicSalary";
        if (formula.contains("{grossSalary}")) return "grossSalary";
        
        return "basicSalary";
    }

    private double nullToZero(Double v) {
        return v != null ? v : 0;
    }
}
