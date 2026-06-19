package com.uhr.payroll.repository;

import com.uhr.payroll.entity.CountryTaxRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface CountryTaxRuleRepository extends JpaRepository<CountryTaxRule, UUID> {
  List<CountryTaxRule> findByCountryCodeAndYearAndIsActiveTrue(String countryCode, Integer year);
  List<CountryTaxRule> findByProfileId(UUID profileId);
  List<CountryTaxRule> findByCountryCode(String countryCode);
}
