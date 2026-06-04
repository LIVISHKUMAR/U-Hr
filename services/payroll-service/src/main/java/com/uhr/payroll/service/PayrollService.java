package com.uhr.payroll.service;

import com.uhr.payroll.dto.FnFResponse;
import com.uhr.payroll.entity.PayrollRun;
import com.uhr.payroll.entity.SalaryStructure;
import com.uhr.payroll.repository.PayrollRunRepository;
import com.uhr.payroll.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PayrollService {

  private final SalaryStructureRepository salaryRepo;
  private final PayrollRunRepository payrollRepo;
  private final PayrollCalculator calculator;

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
    SalaryStructure existing = salaryRepo.findById(id).orElseThrow(() -> new RuntimeException("Salary structure not found"));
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
    for (SalaryStructure s : structures) {
      PayrollRun run = new PayrollRun();
      run.setCompanyId(companyId);
      run.setEmployeeId(s.getEmployeeId());
      run.setMonth(month);
      run.setYear(year);
      calculator.calculatePayrollRun(s, run, month, year);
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
    PayrollRun run = payrollRepo.findById(id).orElseThrow(() -> new RuntimeException("Payroll run not found"));
    run.setStatus("LOCKED");
    return payrollRepo.save(run);
  }

  @Transactional
  public PayrollRun unlockPayrollRun(UUID id) {
    PayrollRun run = payrollRepo.findById(id).orElseThrow(() -> new RuntimeException("Payroll run not found"));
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

  private double nullToZero(Double v) { return v != null ? v : 0; }
}
