package com.uhr.payroll.repository;

import com.uhr.payroll.entity.CountryPublicHoliday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CountryPublicHolidayRepository extends JpaRepository<CountryPublicHoliday, UUID> {
  List<CountryPublicHoliday> findByCountryCodeAndIsActiveTrue(String countryCode);
  List<CountryPublicHoliday> findByProfileId(UUID profileId);
  List<CountryPublicHoliday> findByCountryCodeAndDateBetweenAndIsActiveTrue(
      String countryCode, LocalDate from, LocalDate to);
}
