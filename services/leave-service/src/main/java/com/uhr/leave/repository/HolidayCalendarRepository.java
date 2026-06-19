package com.uhr.leave.repository;

import com.uhr.leave.entity.HolidayCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HolidayCalendarRepository extends JpaRepository<HolidayCalendar, UUID> {
    List<HolidayCalendar> findByCompanyId(UUID companyId);
    List<HolidayCalendar> findByIsActiveTrue();
    Optional<HolidayCalendar> findByCompanyIdAndIsDefaultTrue(UUID companyId);
}
