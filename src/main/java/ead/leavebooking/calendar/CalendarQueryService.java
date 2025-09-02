package ead.leavebooking.calendar;

import ead.leavebooking.calendar.domain.BusinessYear;
import ead.leavebooking.calendar.domain.DateRange;
import ead.leavebooking.calendar.infrastructure.BankHolidayQueryRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CalendarQueryService {

    private final BankHolidayQueryRepository readRepo;
    private final Clock clock;

    public CalendarQueryService(BankHolidayQueryRepository readRepo, Clock clock) {
        this.readRepo = readRepo;
        this.clock = clock;
    }

    public boolean isWorkingDay(LocalDate date) {
        var dow = date.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) return false;
        return readRepo.findViewsBetween(date, date).isEmpty();
    }

    /** Inclusive; excludes weekends + holidays. */
    public int countBusinessDays(LocalDate start, LocalDate end) {
        var ignored = new DateRange(start, end); // validates
        Set<LocalDate> holidayDates = readRepo.findViewsBetween(start, end).stream()
                .map(BankHolidayQueryRepository.BankHolidayView::getDate)
                .collect(Collectors.toSet());

        int count = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            var dow = d.getDayOfWeek();
            if (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY) continue;
            if (holidayDates.contains(d)) continue;
            count++;
        }
        return count;
    }

    public BusinessYear currentBusinessYear() {
        return BusinessYear.forDate(LocalDate.now(clock));
    }

    public BusinessYear businessYearFor(LocalDate date) {
        return BusinessYear.forDate(date);
    }

    public java.util.List<BankHolidayQueryRepository.BankHolidayView> listAllHolidays() {
        return readRepo.findAllViews();
    }

    public java.util.List<BankHolidayQueryRepository.BankHolidayView> listHolidaysForBusinessYear(int startYear) {
        var by = new BusinessYear(startYear);
        return readRepo.findViewsBetween(by.startDate(), by.endDate());
    }
}
