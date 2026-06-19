package com.uhr.leave.repository;

import com.uhr.leave.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HolidayRepository extends JpaRepository<Holiday, UUID> {
    List<Holiday> findByCalendarId(UUID calendarId);
    List<Holiday> findByCalendarIdAndHolidayDateBetween(UUID calendarId, LocalDate from, LocalDate to);

    @Query("SELECT h FROM Holiday h WHERE h.calendarId = :calendarId AND h.holidayDate BETWEEN :from AND :to ORDER BY h.holidayDate")
    List<Holiday> findInRange(@Param("calendarId") UUID calendarId,
                              @Param("from") LocalDate from,
                              @Param("to") LocalDate to);
}
