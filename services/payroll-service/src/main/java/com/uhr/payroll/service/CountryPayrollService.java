package com.uhr.payroll.service;

import com.uhr.payroll.entity.CountryPayrollProfile;
import com.uhr.payroll.entity.CountryPublicHoliday;
import com.uhr.payroll.entity.CountrySocialContribution;
import com.uhr.payroll.entity.CountryTaxRule;
import com.uhr.payroll.repository.CountryPayrollProfileRepository;
import com.uhr.payroll.repository.CountryPublicHolidayRepository;
import com.uhr.payroll.repository.CountrySocialContributionRepository;
import com.uhr.payroll.repository.CountryTaxRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CountryPayrollService {

    private final CountryPayrollProfileRepository profileRepo;
    private final CountryTaxRuleRepository taxRepo;
    private final CountrySocialContributionRepository contributionRepo;
    private final CountryPublicHolidayRepository holidayRepo;

    @Value("${feature.payroll.multi_country:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    // ========== Profiles ==========

    public List<CountryPayrollProfile> listProfiles(UUID companyId) {
        if (!enabled) return List.of();
        return profileRepo.findByCompanyId(companyId);
    }

    public CountryPayrollProfile getProfile(String countryCode, UUID companyId) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        return profileRepo.findByCountryCodeAndCompanyId(countryCode, companyId)
                .orElseThrow(() -> new RuntimeException("Country profile not found: " + countryCode));
    }

    @Transactional
    public CountryPayrollProfile createProfile(CountryPayrollProfile profile) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        profile.setIsActive(true);
        return profileRepo.save(profile);
    }

    @Transactional
    public CountryPayrollProfile updateProfile(UUID id, CountryPayrollProfile patch) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        CountryPayrollProfile existing = profileRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Country profile not found"));
        if (patch.getCountryName() != null) existing.setCountryName(patch.getCountryName());
        if (patch.getCurrencyCode() != null) existing.setCurrencyCode(patch.getCurrencyCode());
        if (patch.getPayFrequency() != null) existing.setPayFrequency(patch.getPayFrequency());
        if (patch.getFiscalYearStartMonth() != null) existing.setFiscalYearStartMonth(patch.getFiscalYearStartMonth());
        if (patch.getFiscalYearStartDay() != null) existing.setFiscalYearStartDay(patch.getFiscalYearStartDay());
        if (patch.getSettings() != null) existing.setSettings(patch.getSettings());
        if (patch.getTaxSystem() != null) existing.setTaxSystem(patch.getTaxSystem());
        if (patch.getMinWageAmount() != null) existing.setMinWageAmount(patch.getMinWageAmount());
        if (patch.getMinWageType() != null) existing.setMinWageType(patch.getMinWageType());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return profileRepo.save(existing);
    }

    // ========== Tax Rules ==========

    public List<CountryTaxRule> listTaxRules(String countryCode, Integer year) {
        if (!enabled) return List.of();
        if (year != null) return taxRepo.findByCountryCodeAndYearAndIsActiveTrue(countryCode, year);
        return taxRepo.findByCountryCode(countryCode);
    }

    public CountryTaxRule getTaxRule(UUID id) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        return taxRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Tax rule not found"));
    }

    @Transactional
    public CountryTaxRule createTaxRule(CountryTaxRule rule) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        rule.setIsActive(true);
        return taxRepo.save(rule);
    }

    @Transactional
    public CountryTaxRule updateTaxRule(UUID id, CountryTaxRule patch) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        CountryTaxRule existing = getTaxRule(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getTaxType() != null) existing.setTaxType(patch.getTaxType());
        if (patch.getYear() != null) existing.setYear(patch.getYear());
        if (patch.getMinIncome() != null) existing.setMinIncome(patch.getMinIncome());
        if (patch.getMaxIncome() != null) existing.setMaxIncome(patch.getMaxIncome());
        if (patch.getRatePercent() != null) existing.setRatePercent(patch.getRatePercent());
        if (patch.getFixedAmount() != null) existing.setFixedAmount(patch.getFixedAmount());
        if (patch.getBrackets() != null) existing.setBrackets(patch.getBrackets());
        if (patch.getExemptions() != null) existing.setExemptions(patch.getExemptions());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return taxRepo.save(existing);
    }

    // ========== Social Contributions ==========

    public List<CountrySocialContribution> listContributions(String countryCode, Integer year) {
        if (!enabled) return List.of();
        if (year != null) return contributionRepo.findByCountryCodeAndYearAndIsActiveTrue(countryCode, year);
        return contributionRepo.findByCountryCode(countryCode);
    }

    public CountrySocialContribution getContribution(UUID id) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        return contributionRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Social contribution not found"));
    }

    @Transactional
    public CountrySocialContribution createContribution(CountrySocialContribution contribution) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        contribution.setIsActive(true);
        return contributionRepo.save(contribution);
    }

    @Transactional
    public CountrySocialContribution updateContribution(UUID id, CountrySocialContribution patch) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        CountrySocialContribution existing = getContribution(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getContributionType() != null) existing.setContributionType(patch.getContributionType());
        if (patch.getYear() != null) existing.setYear(patch.getYear());
        if (patch.getEmployeeRatePercent() != null) existing.setEmployeeRatePercent(patch.getEmployeeRatePercent());
        if (patch.getEmployerRatePercent() != null) existing.setEmployerRatePercent(patch.getEmployerRatePercent());
        if (patch.getMaxCeiling() != null) existing.setMaxCeiling(patch.getMaxCeiling());
        if (patch.getMinCeiling() != null) existing.setMinCeiling(patch.getMinCeiling());
        if (patch.getSettings() != null) existing.setSettings(patch.getSettings());
        if (patch.getStatus() != null) existing.setStatus(patch.getStatus());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return contributionRepo.save(existing);
    }

    // ========== Holidays ==========

    public List<CountryPublicHoliday> listHolidays(String countryCode, Integer year) {
        if (!enabled) return List.of();
        if (year != null) {
            LocalDate from = LocalDate.ofYearDay(year, 1);
            LocalDate to = LocalDate.ofYearDay(year, 365);
            return holidayRepo.findByCountryCodeAndDateBetweenAndIsActiveTrue(countryCode, from, to);
        }
        return holidayRepo.findByCountryCodeAndIsActiveTrue(countryCode);
    }

    public CountryPublicHoliday getHoliday(UUID id) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        return holidayRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Public holiday not found"));
    }

    @Transactional
    public CountryPublicHoliday createHoliday(CountryPublicHoliday holiday) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        holiday.setIsActive(true);
        return holidayRepo.save(holiday);
    }

    @Transactional
    public CountryPublicHoliday updateHoliday(UUID id, CountryPublicHoliday patch) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        CountryPublicHoliday existing = getHoliday(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDate() != null) existing.setDate(patch.getDate());
        if (patch.getType() != null) existing.setType(patch.getType());
        if (patch.getIsRecurring() != null) existing.setIsRecurring(patch.getIsRecurring());
        if (patch.getIsOptional() != null) existing.setIsOptional(patch.getIsOptional());
        if (patch.getRegion() != null) existing.setRegion(patch.getRegion());
        if (patch.getIsActive() != null) existing.setIsActive(patch.getIsActive());
        existing.setUpdatedAt(Instant.now());
        return holidayRepo.save(existing);
    }

    @Transactional
    public void deleteHoliday(UUID id) {
        if (!enabled) throw new RuntimeException("Multi-country payroll feature is disabled");
        holidayRepo.deleteById(id);
    }
}
