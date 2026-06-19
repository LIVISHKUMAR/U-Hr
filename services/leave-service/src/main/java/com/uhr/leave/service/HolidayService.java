package com.uhr.leave.service;

import com.uhr.leave.entity.Holiday;
import com.uhr.leave.entity.HolidayCalendar;
import com.uhr.leave.repository.HolidayCalendarRepository;
import com.uhr.leave.repository.HolidayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class HolidayService {

    private final HolidayCalendarRepository calendarRepo;
    private final HolidayRepository holidayRepo;

    public List<HolidayCalendar> findAllCalendars() { return calendarRepo.findAll(); }

    public List<HolidayCalendar> findCalendarsForCompany(UUID companyId) {
        return calendarRepo.findByCompanyId(companyId);
    }

    public HolidayCalendar findOrCreateDefault(UUID companyId) {
        return calendarRepo.findByCompanyIdAndIsDefaultTrue(companyId)
                .orElseGet(() -> {
                    HolidayCalendar c = new HolidayCalendar();
                    c.setCompanyId(companyId);
                    c.setName("Default Calendar");
                    c.setCode("DEFAULT");
                    c.setIsDefault(true);
                    c.setIsActive(true);
                    return calendarRepo.save(c);
                });
    }

    @Transactional
    public HolidayCalendar createCalendar(HolidayCalendar calendar) {
        if (Boolean.TRUE.equals(calendar.getIsDefault())) {
            calendarRepo.findByCompanyIdAndIsDefaultTrue(calendar.getCompanyId())
                    .ifPresent(existing -> existing.setIsDefault(false));
        }
        return calendarRepo.save(calendar);
    }

    @Transactional
    public HolidayCalendar updateCalendar(UUID id, HolidayCalendar updated) {
        HolidayCalendar existing = calendarRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Calendar not found"));
        existing.setName(updated.getName());
        existing.setCode(updated.getCode());
        existing.setDescription(updated.getDescription());
        existing.setCountry(updated.getCountry());
        existing.setRegion(updated.getRegion());
        existing.setIsActive(updated.getIsActive());
        if (Boolean.TRUE.equals(updated.getIsDefault())) {
            existing.setIsDefault(true);
        }
        return calendarRepo.save(existing);
    }

    @Transactional
    public void deleteCalendar(UUID id) { calendarRepo.deleteById(id); }

    public List<Holiday> listHolidays(UUID calendarId) {
        return holidayRepo.findByCalendarId(calendarId);
    }

    public List<Holiday> listHolidaysForYear(Integer year) {
        int y = year != null ? year : LocalDate.now().getYear();
        LocalDate from = LocalDate.of(y, 1, 1);
        LocalDate to = LocalDate.of(y, 12, 31);
        List<HolidayCalendar> calendars = calendarRepo.findAll();
        List<Holiday> out = new java.util.ArrayList<>();
        for (HolidayCalendar c : calendars) {
            out.addAll(holidayRepo.findInRange(c.getId(), from, to));
        }
        return out;
    }

    public List<Holiday> findHolidaysInRange(UUID calendarId, LocalDate from, LocalDate to) {
        return holidayRepo.findInRange(calendarId, from, to);
    }

    @Transactional
    public Holiday addHoliday(Holiday h) { return holidayRepo.save(h); }

    @Transactional
    public Holiday updateHoliday(UUID id, Holiday updated) {
        Holiday existing = holidayRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Holiday not found"));
        existing.setName(updated.getName());
        existing.setHolidayDate(updated.getHolidayDate());
        existing.setHolidayType(updated.getHolidayType());
        existing.setIsOptional(updated.getIsOptional());
        existing.setDescription(updated.getDescription());
        return holidayRepo.save(existing);
    }

    @Transactional
    public void deleteHoliday(UUID id) { holidayRepo.deleteById(id); }

    /** Count holidays in [from..to] for the given calendar. */
    public long countHolidays(UUID calendarId, LocalDate from, LocalDate to) {
        return findHolidaysInRange(calendarId, from, to).stream()
                .filter(h -> !Boolean.TRUE.equals(h.getIsOptional()))
                .count();
    }

    /**
     * Working days in the range excluding weekends (Sat/Sun) and non-optional
     * holidays from the supplied calendar. Returns 0 if calendarId is null.
     */
    public double workingDays(UUID calendarId, LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) return 0.0;
        Set<LocalDate> holidayDates = new HashSet<>();
        if (calendarId != null) {
            findHolidaysInRange(calendarId, from, to).stream()
                    .filter(h -> !Boolean.TRUE.equals(h.getIsOptional()))
                    .forEach(h -> holidayDates.add(h.getHolidayDate()));
        }
        long count = 0;
        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            DayOfWeek dow = cursor.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && !holidayDates.contains(cursor)) {
                count++;
            }
            cursor = cursor.plusDays(1);
        }
        return count;
    }
}
