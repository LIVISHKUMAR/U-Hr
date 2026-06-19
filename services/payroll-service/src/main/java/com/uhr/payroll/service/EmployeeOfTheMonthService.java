package com.uhr.payroll.service;

import com.uhr.payroll.entity.EmployeeOfTheMonth;
import com.uhr.payroll.entity.SalaryStructure;
import com.uhr.payroll.repository.EmployeeOfTheMonthRepository;
import com.uhr.payroll.repository.SalaryStructureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeOfTheMonthService {

    private final EmployeeOfTheMonthRepository eotmRepository;
    private final SalaryStructureRepository salaryRepository;

    @Transactional
    public EmployeeOfTheMonth selectEotm(UUID companyId, UUID employeeId, Integer month, Integer year,
                                         String bonusType, Double bonusAmount, Double bonusPercentage,
                                         Boolean isTaxable, String reason, UUID selectedBy) {
        Optional<EmployeeOfTheMonth> existing = eotmRepository.findActiveEotm(companyId, month, year);
        if (existing.isPresent()) {
            throw new RuntimeException("Employee of the Month already selected for " + month + "/" + year);
        }

        SalaryStructure salary = salaryRepository.findByEmployeeIdAndIsActiveTrue(employeeId)
            .orElseThrow(() -> new RuntimeException("No active salary structure found for employee"));

        double calculatedBonus = calculateBonus(salary, bonusType, bonusAmount, bonusPercentage);

        EmployeeOfTheMonth eotm = new EmployeeOfTheMonth();
        eotm.setCompanyId(companyId);
        eotm.setEmployeeId(employeeId);
        eotm.setAwardMonth(month);
        eotm.setAwardYear(year);
        eotm.setBonusType(bonusType);
        eotm.setBonusAmount(bonusAmount);
        eotm.setBonusPercentage(bonusPercentage);
        eotm.setCalculatedBonus(calculatedBonus);
        eotm.setIsTaxable(isTaxable);
        eotm.setReason(reason);
        eotm.setSelectedBy(selectedBy);
        eotm.setStatus("ACTIVE");

        log.info("Employee of the Month selected: Employee {} for {}/{} with bonus {}",
                employeeId, month, year, calculatedBonus);

        return eotmRepository.save(eotm);
    }

    public Optional<EmployeeOfTheMonth> getEotm(UUID companyId, Integer month, Integer year) {
        return eotmRepository.findActiveEotm(companyId, month, year);
    }

    public List<EmployeeOfTheMonth> getEotmHistory(UUID companyId) {
        return eotmRepository.findEotmHistory(companyId);
    }

    public Optional<EmployeeOfTheMonth> getEmployeeEotm(UUID employeeId, Integer month, Integer year) {
        return eotmRepository.findByEmployeeAndPeriod(employeeId, month, year);
    }

    @Transactional
    public EmployeeOfTheMonth revokeEotm(UUID eotmId) {
        EmployeeOfTheMonth eotm = eotmRepository.findById(eotmId)
            .orElseThrow(() -> new RuntimeException("Employee of the Month record not found"));
        eotm.setStatus("REVOKED");
        return eotmRepository.save(eotm);
    }

    public double calculateBonus(SalaryStructure salary, String bonusType,
                                 Double bonusAmount, Double bonusPercentage) {
        double basicSalary = salary.getBasicSalary() != null ? salary.getBasicSalary() : 0;

        if ("PERCENTAGE".equalsIgnoreCase(bonusType) && bonusPercentage != null) {
            return Math.round(basicSalary * bonusPercentage / 100.0 * 100.0) / 100.0;
        } else if ("FIXED".equalsIgnoreCase(bonusType) && bonusAmount != null) {
            return Math.round(bonusAmount * 100.0) / 100.0;
        }

        return 0;
    }
}
