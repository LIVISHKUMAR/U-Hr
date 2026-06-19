package com.uhr.payroll.service;

import com.uhr.payroll.entity.EmployeeOfTheMonth;
import com.uhr.payroll.entity.PayrollAuditLog;
import com.uhr.payroll.entity.PayrollComponent;
import com.uhr.payroll.entity.PayrollConfig;
import com.uhr.payroll.entity.PayrollRun;
import com.uhr.payroll.entity.SalaryStructure;
import com.uhr.payroll.repository.EmployeeOfTheMonthRepository;
import com.uhr.payroll.repository.PayrollAuditLogRepository;
import com.uhr.payroll.repository.PayrollComponentRepository;
import com.uhr.payroll.repository.PayrollConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class PayrollCalculator {

    private final RuleEngineService ruleEngine;
    private final PayrollConfigRepository configRepository;
    private final PayrollComponentRepository componentRepository;
    private final PayrollAuditLogRepository auditLogRepository;
    private final EmployeeOfTheMonthRepository eotmRepository;

    public Map<String, Double> calculateWithConfig(UUID companyId, SalaryStructure salary) {
        PayrollConfig config = configRepository.findByCompanyIdAndIsActiveTrue(companyId)
            .orElseThrow(() -> new RuntimeException("No active payroll config found for company: " + companyId));

        return calculateWithConfig(config, salary);
    }

    public Map<String, Double> calculateWithConfig(PayrollConfig config, SalaryStructure salary) {
        Map<String, Double> inputValues = new HashMap<>();
        inputValues.put("basicSalary", nullToZero(salary.getBasicSalary()));
        inputValues.put("hra", nullToZero(salary.getHra()));
        inputValues.put("transportAllowance", nullToZero(salary.getTransportAllowance()));
        inputValues.put("medicalAllowance", nullToZero(salary.getMedicalAllowance()));
        inputValues.put("specialAllowance", nullToZero(salary.getSpecialAllowance()));
        inputValues.put("performanceBonus", nullToZero(salary.getPerformanceBonus()));
        inputValues.put("overtimePay", nullToZero(salary.getOvertimePay()));
        inputValues.put("shiftAllowance", nullToZero(salary.getShiftAllowance()));
        inputValues.put("otherAllowances", nullToZero(salary.getOtherAllowances()));
        inputValues.put("loanRecovery", nullToZero(salary.getLoanRecovery()));
        inputValues.put("advanceRecovery", nullToZero(salary.getAdvanceRecovery()));
        inputValues.put("otherDeductions", nullToZero(salary.getOtherDeductions()));

        return ruleEngine.calculatePayroll(config.getId(), salary, inputValues);
    }

    public void calculateWithAudit(UUID companyId, UUID employeeId, UUID payrollRunId,
                                   SalaryStructure salary, Integer month, Integer year) {
        PayrollConfig config = configRepository.findByCompanyIdAndIsActiveTrue(companyId)
            .orElseThrow(() -> new RuntimeException("No active payroll config found for company: " + companyId));

        Map<String, Double> results = calculateWithConfig(config, salary);

        List<PayrollComponent> components = componentRepository.findByConfigIdAndIsActiveTrue(config.getId());

        for (PayrollComponent component : components) {
            Double value = results.get(component.getCode());
            if (value != null) {
                PayrollAuditLog auditLog = new PayrollAuditLog();
                auditLog.setCompanyId(companyId);
                auditLog.setEmployeeId(employeeId);
                auditLog.setPayrollRunId(payrollRunId);
                auditLog.setComponentCode(component.getCode());
                auditLog.setComponentType(component.getComponentType());
                auditLog.setCalculatedValue(value);
                auditLog.setCalculationMethod(component.getCalculationType());
                auditLog.setMonth(month);
                auditLog.setYear(year);
                auditLog.setCalculationDetails(buildCalculationDetails(component, value));
                auditLogRepository.save(auditLog);
            }
        }
    }

    private String buildCalculationDetails(PayrollComponent component, double value) {
        StringBuilder details = new StringBuilder();
        details.append("{\"component\":\"").append(component.getCode()).append("\",");
        details.append("\"type\":\"").append(component.getCalculationType()).append("\",");
        
        switch (component.getCalculationType().toUpperCase()) {
            case "FIXED":
                details.append("\"fixedAmount\":").append(component.getFixedAmount());
                break;
            case "PERCENTAGE":
                details.append("\"percentage\":").append(component.getPercentage());
                details.append(",\"base\":\"basicSalary\"");
                break;
            case "FORMULA":
                details.append("\"formula\":\"").append(component.getFormula()).append("\"");
                break;
        }
        
        details.append(",\"result\":").append(value).append("}");
        return details.toString();
    }

    public void calculate(SalaryStructure s) {
        double basic = nullToZero(s.getBasicSalary());
        double da = 0;
        double pfWages = Math.min(basic + da, 15000);

        double pfEmployee = Math.round(pfWages * 0.12 * 100.0) / 100.0;
        double pfEmployer = Math.round(pfWages * 0.0367 * 100.0) / 100.0;

        double grossEarnings = sum(
            basic, nullToZero(s.getHra()), nullToZero(s.getTransportAllowance()),
            nullToZero(s.getMedicalAllowance()), nullToZero(s.getSpecialAllowance()),
            nullToZero(s.getPerformanceBonus()), nullToZero(s.getOvertimePay()),
            nullToZero(s.getShiftAllowance()), nullToZero(s.getOtherAllowances())
        );

        double esiEmployee = 0;
        double esiEmployer = 0;
        if (grossEarnings <= 21000) {
            esiEmployee = Math.round(grossEarnings * 0.0075 * 100.0) / 100.0;
            esiEmployer = Math.round(grossEarnings * 0.0325 * 100.0) / 100.0;
        }

        double professionalTax = calculateProfessionalTax(grossEarnings);
        double incomeTax = 0;

        double totalDeductions = pfEmployee + esiEmployee + professionalTax + incomeTax
                + nullToZero(s.getLoanRecovery()) + nullToZero(s.getAdvanceRecovery())
                + nullToZero(s.getOtherDeductions());

        s.setProvidentFund(pfEmployee);
        s.setEsi(esiEmployee);
        s.setProfessionalTax(professionalTax);
        s.setIncomeTax(incomeTax);
        s.setGrossSalary(grossEarnings);
        s.setNetSalary(Math.round((grossEarnings - totalDeductions) * 100.0) / 100.0);
    }

    public void calculatePayrollRun(SalaryStructure s, PayrollRun run, int month, int year) {
        double basic = nullToZero(s.getBasicSalary());
        double da = 0;
        double pfWages = Math.min(basic + da, 15000);

        double pfEmployee = Math.round(pfWages * 0.12 * 100.0) / 100.0;
        double esiEmployee = 0;
        double grossEarnings = sum(
            basic, nullToZero(s.getHra()), nullToZero(s.getTransportAllowance()),
            nullToZero(s.getMedicalAllowance()), nullToZero(s.getSpecialAllowance()),
            nullToZero(s.getPerformanceBonus()), nullToZero(s.getOvertimePay()),
            nullToZero(s.getShiftAllowance()), nullToZero(s.getOtherAllowances())
        );
        if (grossEarnings <= 21000) {
            esiEmployee = Math.round(grossEarnings * 0.0075 * 100.0) / 100.0;
        }

        double professionalTax = calculateProfessionalTax(grossEarnings);
        double tds = calculateTds(grossEarnings * 12, nullToZero(s.getIncomeTax()));

        double totalDeductions = pfEmployee + esiEmployee + professionalTax + tds
                + nullToZero(s.getLoanRecovery());

        run.setGrossPay(grossEarnings);
        run.setTotalDeductions(totalDeductions);
        run.setNetPay(Math.round((grossEarnings - totalDeductions) * 100.0) / 100.0);
        run.setPf(pfEmployee);
        run.setEsi(esiEmployee);
        run.setProfessionalTax(professionalTax);
        run.setTds(tds);
        run.setBonus(nullToZero(s.getPerformanceBonus()));
        run.setOvertimePay(nullToZero(s.getOvertimePay()));
        run.setLoanRecovery(nullToZero(s.getLoanRecovery()));
        run.setStatus("CALCULATED");
        run.setProcessedDate(LocalDate.now());
    }

    public void calculatePayrollRunWithConfig(UUID companyId, SalaryStructure s, PayrollRun run, int month, int year) {
        try {
            PayrollConfig config = configRepository.findByCompanyIdAndIsActiveTrue(companyId)
                .orElse(null);

            if (config != null) {
                Map<String, Double> results = calculateWithConfig(config, s);

                double grossEarnings = calculateGrossFromResults(results);
                double totalDeductions = calculateDeductionsFromResults(results);

                double eotmBonus = 0;
                Optional<EmployeeOfTheMonth> eotmOpt = eotmRepository.findActiveEotm(companyId, month, year);
                if (eotmOpt.isPresent() && eotmOpt.get().getEmployeeId().equals(s.getEmployeeId())) {
                    eotmBonus = eotmOpt.get().getCalculatedBonus();
                    grossEarnings += eotmBonus;

                    PayrollAuditLog eotmAudit = new PayrollAuditLog();
                    eotmAudit.setCompanyId(companyId);
                    eotmAudit.setEmployeeId(s.getEmployeeId());
                    eotmAudit.setPayrollRunId(run.getId());
                    eotmAudit.setComponentCode("EOTM_BONUS");
                    eotmAudit.setComponentType("EARNING");
                    eotmAudit.setCalculatedValue(eotmBonus);
                    eotmAudit.setCalculationMethod("FIXED");
                    eotmAudit.setMonth(month);
                    eotmAudit.setYear(year);
                    eotmAudit.setCalculationDetails("{\"component\":\"EOTM_BONUS\",\"type\":\"EMPLOYEE_OF_MONTH\",\"bonusType\":\"" 
                        + eotmOpt.get().getBonusType() + "\",\"result\":" + eotmBonus + "}");
                    auditLogRepository.save(eotmAudit);
                }

                double netPay = grossEarnings - totalDeductions;

                run.setGrossPay(Math.round(grossEarnings * 100.0) / 100.0);
                run.setTotalDeductions(Math.round(totalDeductions * 100.0) / 100.0);
                run.setNetPay(Math.round(netPay * 100.0) / 100.0);
                run.setPf(results.getOrDefault("PF_EMPLOYEE", 0.0));
                run.setEsi(results.getOrDefault("ESI_EMPLOYEE", 0.0));
                run.setProfessionalTax(results.getOrDefault("PROFESSIONAL_TAX", 0.0));
                run.setTds(results.getOrDefault("TDS", 0.0));
                run.setBonus(results.getOrDefault("PERFORMANCE_BONUS", 0.0));
                run.setOvertimePay(results.getOrDefault("OVERTIME_PAY", 0.0));
                run.setLoanRecovery(results.getOrDefault("LOAN_RECOVERY", 0.0));
                run.setEotmBonus(eotmBonus);
                run.setStatus("CALCULATED");
                run.setProcessedDate(LocalDate.now());

                calculateWithAudit(companyId, s.getEmployeeId(), run.getId(), s, month, year);
                return;
            }
        } catch (Exception e) {
            log.warn("Error using config-based calculation for company {}, falling back to legacy: {}", 
                companyId, e.getMessage());
        }

        calculatePayrollRun(s, run, month, year);
    }

    private double calculateGrossFromResults(Map<String, Double> results) {
        double gross = 0;
        for (Map.Entry<String, Double> entry : results.entrySet()) {
            if (entry.getKey().contains("ALLOWANCE") || entry.getKey().contains("BONUS") || 
                entry.getKey().contains("OVERTIME") || entry.getKey().contains("BASIC") ||
                entry.getKey().contains("HRA")) {
                gross += entry.getValue();
            }
        }
        return gross;
    }

    private double calculateDeductionsFromResults(Map<String, Double> results) {
        double deductions = 0;
        for (Map.Entry<String, Double> entry : results.entrySet()) {
            if (entry.getKey().contains("TAX") || entry.getKey().contains("PF") || 
                entry.getKey().contains("ESI") || entry.getKey().contains("DEDUCTION") ||
                entry.getKey().contains("LOAN") || entry.getKey().contains("ADVANCE")) {
                deductions += entry.getValue();
            }
        }
        return deductions;
    }

    public double calculateGratuity(double lastBasic, long yearsOfService) {
        if (yearsOfService < 5) return 0;
        return Math.round((lastBasic * 15 * yearsOfService / 26.0) * 100.0) / 100.0;
    }

    public double calculateFnFGratuity(double lastBasic, LocalDate joiningDate, LocalDate lastWorkingDate) {
        long months = ChronoUnit.MONTHS.between(joiningDate, lastWorkingDate);
        long years = months / 12;
        if (years < 5) return 0;
        return Math.round((lastBasic * 15 * years / 26.0) * 100.0) / 100.0;
    }

    private double calculateProfessionalTax(double monthlyGross) {
        if (monthlyGross <= 7500) return 0;
        if (monthlyGross <= 10000) return 175;
        return 200;
    }

    private double calculateTds(double annualGross, double declaredTds) {
        if (declaredTds > 0) return Math.round(declaredTds / 12.0 * 100.0) / 100.0;
        double taxable = annualGross - 50000;
        double tax = 0;
        if (taxable > 300000) {
            double slab2 = Math.min(taxable - 300000, 300000);
            tax += slab2 * 0.05;
        }
        if (taxable > 600000) {
            double slab3 = Math.min(taxable - 600000, 300000);
            tax += slab3 * 0.10;
        }
        if (taxable > 900000) {
            double slab4 = Math.min(taxable - 900000, 300000);
            tax += slab4 * 0.15;
        }
        if (taxable > 1200000) {
            double slab5 = Math.min(taxable - 1200000, 300000);
            tax += slab5 * 0.20;
        }
        if (taxable > 1500000) {
            tax += (taxable - 1500000) * 0.30;
        }
        double cess = tax * 0.04;
        return Math.round((tax + cess) / 12.0 * 100.0) / 100.0;
    }

    private double nullToZero(Double v) { return v != null ? v : 0; }

    private double sum(Double... values) {
        double total = 0;
        for (Double v : values) total += nullToZero(v);
        return total;
    }
}
