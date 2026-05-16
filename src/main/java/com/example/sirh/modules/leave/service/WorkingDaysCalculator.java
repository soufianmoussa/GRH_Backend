package com.example.sirh.modules.leave.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WorkingDaysCalculator {

    private final PublicHolidayService publicHolidayService;

    /**
     * Calculates working days between start and end (inclusive).
     * Excludes Saturdays, Sundays, and Moroccan public holidays.
     *
     * @param start start date (inclusive)
     * @param end   end date (inclusive)
     * @return number of working days, 0 if invalid range
     */
    public int calculateWorkingDays(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            return 0;
        }
        if (start.isAfter(end)) {
            return 0;
        }

        Set<LocalDate> holidays = publicHolidayService.getHolidaysForRange(start, end);
        int count = 0;
        LocalDate current = start;

        while (!current.isAfter(end)) {
            DayOfWeek day = current.getDayOfWeek();
            boolean isWeekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);
            boolean isHoliday = holidays.contains(current);

            if (!isWeekend && !isHoliday) {
                count++;
            }
            current = current.plusDays(1);
        }

        return count;
    }
}
