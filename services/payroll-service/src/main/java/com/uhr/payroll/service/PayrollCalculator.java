package com.uhr.payroll.service;

import com.uhr.payroll.entity.PayrollRun;
import com.uhr.payroll.entity.SalaryStructure;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class PayrollCalculator {

    private static final double PF_EMPLOYEE_RATE = 0.12;
    private static final double PF_EMPLOYER_RATE = 0.0367;
    private static final double EPS_RATE = 0.0833;
    private static final double EDLI_RATE = 0.005;
    private static final double PF_ADMIN_RATE = 0.005;
    private static final double ESI_EMPLOYEE_RATE = 0.0075;
    private static final double ESI_EMPLOYER_RATE = 0.0325;
    private static final double ESI_THRESHOLD = 21000;
    private static final double PF_MAX_WAGE = 15000;
    private static final double GRATUITY_RATE = 0.0481;

    public void calculate(SalaryStructure s) {
        double basic = nullToZero(s.getBasicSalary());
        double da = 0;
        double pfWages = Math.min(basic + da, PF_MAX_WAGE);

        double pfEmployee = Math.round(pfWages * PF_EMPLOYEE_RATE * 100.0) / 100.0;
        double pfEmployer = Math.round(pfWages * PF_EMPLOYER_RATE * 100.0) / 100.0;
        double eps = Math.round(Math.min(pfWages * EPS_RATE, 1250.0) * 100.0) / 100.0;
        double edli = Math.round(pfWages * EDLI_RATE * 100.0) / 100.0;

        double grossEarnings = sum(
            basic, nullToZero(s.getHra()), nullToZero(s.getTransportAllowance()),
            nullToZero(s.getMedicalAllowance()), nullToZero(s.getSpecialAllowance()),
            nullToZero(s.getPerformanceBonus()), nullToZero(s.getOvertimePay()),
            nullToZero(s.getShiftAllowance()), nullToZero(s.getOtherAllowances())
        );

        double grossForEsi = grossEarnings;
        double esiEmployee = 0;
        double esiEmployer = 0;
        if (grossForEsi <= ESI_THRESHOLD) {
            esiEmployee = Math.round(grossForEsi * ESI_EMPLOYEE_RATE * 100.0) / 100.0;
            esiEmployer = Math.round(grossForEsi * ESI_EMPLOYER_RATE * 100.0) / 100.0;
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
        double pfWages = Math.min(basic + da, PF_MAX_WAGE);

        double pfEmployee = Math.round(pfWages * PF_EMPLOYEE_RATE * 100.0) / 100.0;
        double esiEmployee = 0;
        double grossEarnings = sum(
            basic, nullToZero(s.getHra()), nullToZero(s.getTransportAllowance()),
            nullToZero(s.getMedicalAllowance()), nullToZero(s.getSpecialAllowance()),
            nullToZero(s.getPerformanceBonus()), nullToZero(s.getOvertimePay()),
            nullToZero(s.getShiftAllowance()), nullToZero(s.getOtherAllowances())
        );
        if (grossEarnings <= ESI_THRESHOLD) {
            esiEmployee = Math.round(grossEarnings * ESI_EMPLOYEE_RATE * 100.0) / 100.0;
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
