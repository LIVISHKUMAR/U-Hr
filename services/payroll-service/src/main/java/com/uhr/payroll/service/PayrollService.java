package com.uhr.payroll.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uhr.payroll.dto.FnFResponse;
import com.uhr.payroll.entity.EmployeeOfTheMonth;
import com.uhr.payroll.entity.PayrollAuditLog;
import com.uhr.payroll.entity.PayrollConfig;
import com.uhr.payroll.entity.PayrollRun;
import com.uhr.payroll.entity.Payslip;
import com.uhr.payroll.entity.SalaryStructure;
import com.uhr.payroll.repository.EmployeeOfTheMonthRepository;
import com.uhr.payroll.repository.PayrollAuditLogRepository;
import com.uhr.payroll.repository.PayrollConfigRepository;
import com.uhr.payroll.repository.PayrollRunRepository;
import com.uhr.payroll.repository.PayslipRepository;
import com.uhr.payroll.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayrollService {

    private final SalaryStructureRepository salaryRepo;
    private final PayrollRunRepository payrollRepo;
    private final PayrollCalculator calculator;
    private final PayrollConfigRepository configRepository;
    private final PayslipRepository payslipRepository;
    private final PayrollAuditLogRepository auditLogRepository;
    private final EmployeeOfTheMonthRepository eotmRepository;
    private final ObjectMapper objectMapper;

    public Optional<SalaryStructure> getSalaryStructure(UUID employeeId) {
        return salaryRepo.findByEmployeeIdAndIsActiveTrue(employeeId);
    }

    @Transactional
    public SalaryStructure createSalaryStructure(SalaryStructure s) {
        calculator.calculate(s);
        return salaryRepo.save(s);
    }

    @Transactional
    public SalaryStructure updateSalaryStructure(UUID id, SalaryStructure updated) {
        SalaryStructure existing = salaryRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Salary structure not found"));
        
        existing.setBasicSalary(updated.getBasicSalary());
        existing.setHra(updated.getHra());
        existing.setTransportAllowance(updated.getTransportAllowance());
        existing.setMedicalAllowance(updated.getMedicalAllowance());
        existing.setSpecialAllowance(updated.getSpecialAllowance());
        existing.setPerformanceBonus(updated.getPerformanceBonus());
        existing.setOvertimePay(updated.getOvertimePay());
        existing.setShiftAllowance(updated.getShiftAllowance());
        existing.setOtherAllowances(updated.getOtherAllowances());
        existing.setProvidentFund(updated.getProvidentFund());
        existing.setEsi(updated.getEsi());
        existing.setProfessionalTax(updated.getProfessionalTax());
        existing.setIncomeTax(updated.getIncomeTax());
        existing.setLoanRecovery(updated.getLoanRecovery());
        existing.setAdvanceRecovery(updated.getAdvanceRecovery());
        existing.setOtherDeductions(updated.getOtherDeductions());
        existing.setEffectiveFrom(updated.getEffectiveFrom());
        existing.setEffectiveTo(updated.getEffectiveTo());
        existing.setIsActive(updated.getIsActive());
        
        calculator.calculate(existing);
        return salaryRepo.save(existing);
    }

    @Transactional
    public List<PayrollRun> calculatePayroll(UUID companyId, Integer month, Integer year) {
        List<SalaryStructure> structures = salaryRepo.findByCompanyId(companyId);
        
        Optional<PayrollConfig> configOpt = configRepository.findByCompanyIdAndIsActiveTrue(companyId);
        boolean useConfig = configOpt.isPresent();
        
        for (SalaryStructure s : structures) {
            PayrollRun run = new PayrollRun();
            run.setCompanyId(companyId);
            run.setEmployeeId(s.getEmployeeId());
            run.setMonth(month);
            run.setYear(year);
            
            if (useConfig) {
                calculator.calculatePayrollRunWithConfig(companyId, s, run, month, year);
            } else {
                calculator.calculatePayrollRun(s, run, month, year);
            }
            
            payrollRepo.save(run);
        }
        
        return payrollRepo.findByCompanyIdAndMonthAndYear(companyId, month, year);
    }

    public List<PayrollRun> findByEmployee(UUID employeeId) {
        return payrollRepo.findByEmployeeId(employeeId);
    }

    public List<PayrollRun> findByRun(UUID companyId, Integer month, Integer year) {
        return payrollRepo.findByCompanyIdAndMonthAndYear(companyId, month, year);
    }

    @Transactional
    public PayrollRun lockPayrollRun(UUID id) {
        PayrollRun run = payrollRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Payroll run not found"));
        run.setStatus("LOCKED");
        return payrollRepo.save(run);
    }

    @Transactional
    public PayrollRun unlockPayrollRun(UUID id) {
        PayrollRun run = payrollRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Payroll run not found"));
        run.setStatus("CALCULATED");
        return payrollRepo.save(run);
    }

    public FnFResponse calculateFnF(UUID employeeId) {
        return salaryRepo.findByEmployeeIdAndIsActiveTrue(employeeId)
            .map(s -> {
                double lastBasic = nullToZero(s.getBasicSalary());
                long yearsOfService = 5;
                double gratuity = calculator.calculateGratuity(lastBasic, yearsOfService);
                double leaveEncashment = 0;
                double noticePayBuyout = 0;
                double bonusProrata = nullToZero(s.getPerformanceBonus()) / 12 * yearsOfService;
                double totalEarnings = gratuity + leaveEncashment + noticePayBuyout + bonusProrata;
                double deductions = nullToZero(s.getLoanRecovery()) + nullToZero(s.getAdvanceRecovery());
                double netSettlement = Math.round((totalEarnings - deductions) * 100.0) / 100.0;
                return new FnFResponse(employeeId, totalEarnings, deductions, netSettlement,
                    gratuity, leaveEncashment, noticePayBuyout, "FnF calculated with statutory gratuity");
            })
            .orElse(new FnFResponse(employeeId, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, "No active salary structure found"));
    }

    public Payslip generatePayslip(UUID employeeId, Integer month, Integer year) {
        SalaryStructure salary = salaryRepo.findByEmployeeIdAndIsActiveTrue(employeeId)
            .orElseThrow(() -> new RuntimeException("No active salary structure found for employee: " + employeeId));

        Optional<Payslip> existingPayslip = payslipRepository.findByEmployeeIdAndMonthAndYear(employeeId, month, year);
        if (existingPayslip.isPresent()) {
            return existingPayslip.get();
        }

        PayrollRun payrollRun = new PayrollRun();
        payrollRun.setCompanyId(salary.getCompanyId());
        payrollRun.setEmployeeId(employeeId);
        payrollRun.setMonth(month);
        payrollRun.setYear(year);
        
        calculator.calculatePayrollRunWithConfig(salary.getCompanyId(), salary, payrollRun, month, year);
        payrollRepo.save(payrollRun);

        Payslip payslip = new Payslip();
        payslip.setCompanyId(salary.getCompanyId());
        payslip.setEmployeeId(employeeId);
        payslip.setPayrollRunId(payrollRun.getId());
        payslip.setMonth(month);
        payslip.setYear(year);
        payslip.setGrossSalary(payrollRun.getGrossPay());
        payslip.setTotalDeductions(payrollRun.getTotalDeductions());
        payslip.setNetSalary(payrollRun.getNetPay());
        payslip.setStatus("GENERATED");
        
        try {
            Map<String, Object> payslipData = new LinkedHashMap<>();
            payslipData.put("employeeId", employeeId);
            payslipData.put("month", month);
            payslipData.put("year", year);
            payslipData.put("grossSalary", payrollRun.getGrossPay());
            payslipData.put("totalDeductions", payrollRun.getTotalDeductions());
            payslipData.put("netSalary", payrollRun.getNetPay());
            payslipData.put("pf", payrollRun.getPf());
            payslipData.put("esi", payrollRun.getEsi());
            payslipData.put("tds", payrollRun.getTds());
            payslipData.put("professionalTax", payrollRun.getProfessionalTax());
            payslipData.put("bonus", payrollRun.getBonus());
            payslipData.put("overtimePay", payrollRun.getOvertimePay());
            payslipData.put("loanRecovery", payrollRun.getLoanRecovery());
            
            if (payrollRun.getEotmBonus() != null && payrollRun.getEotmBonus() > 0) {
                payslipData.put("eotmBonus", payrollRun.getEotmBonus());
                
                Optional<EmployeeOfTheMonth> eotmOpt = eotmRepository.findActiveEotm(
                    salary.getCompanyId(), month, year);
                if (eotmOpt.isPresent()) {
                    Map<String, Object> eotmDetails = new LinkedHashMap<>();
                    eotmDetails.put("bonusType", eotmOpt.get().getBonusType());
                    eotmDetails.put("bonusAmount", eotmOpt.get().getBonusAmount());
                    eotmDetails.put("bonusPercentage", eotmOpt.get().getBonusPercentage());
                    eotmDetails.put("isTaxable", eotmOpt.get().getIsTaxable());
                    eotmDetails.put("reason", eotmOpt.get().getReason());
                    payslipData.put("eotmDetails", eotmDetails);
                }
            }
            
            List<PayrollAuditLog> auditLogs = auditLogRepository.findByPayrollRunId(payrollRun.getId());
            payslipData.put("breakdown", auditLogs);
            
            payslip.setPayslipData(objectMapper.writeValueAsString(payslipData));
        } catch (Exception e) {
            log.error("Error generating payslip data: {}", e.getMessage());
            payslip.setPayslipData("{}");
        }

        return payslipRepository.save(payslip);
    }

    public List<Payslip> getPayslipsByEmployee(UUID employeeId) {
        return payslipRepository.findByEmployeeId(employeeId);
    }

    public Payslip getPayslip(UUID payslipId) {
        return payslipRepository.findById(payslipId)
            .orElseThrow(() -> new RuntimeException("Payslip not found: " + payslipId));
    }

    public List<PayrollAuditLog> getAuditLogs(UUID payrollRunId) {
        return auditLogRepository.findByPayrollRunId(payrollRunId);
    }

    public List<PayrollAuditLog> getAuditLogsByEmployee(UUID employeeId, Integer month, Integer year) {
        return auditLogRepository.findByEmployeeIdAndMonthAndYear(employeeId, month, year);
    }

    private double nullToZero(Double v) { return v != null ? v : 0; }
}
