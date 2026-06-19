package com.uhr.payroll.repository;

import com.uhr.payroll.entity.CountrySocialContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface CountrySocialContributionRepository extends JpaRepository<CountrySocialContribution, UUID> {
  List<CountrySocialContribution> findByCountryCodeAndYearAndIsActiveTrue(String countryCode, Integer year);
  List<CountrySocialContribution> findByProfileId(UUID profileId);
  List<CountrySocialContribution> findByCountryCode(String countryCode);
}
