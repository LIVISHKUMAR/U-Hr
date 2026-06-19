package com.uhr.payroll.repository;

import com.uhr.payroll.entity.CountryPayrollProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CountryPayrollProfileRepository extends JpaRepository<CountryPayrollProfile, UUID> {
  List<CountryPayrollProfile> findByIsActiveTrue();
  List<CountryPayrollProfile> findByCompanyId(UUID companyId);
  Optional<CountryPayrollProfile> findByCountryCodeAndCompanyId(String countryCode, UUID companyId);
}
