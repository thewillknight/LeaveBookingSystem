package ead.leavebooking.calendar;

import ead.leavebooking.calendar.infrastructure.BankHolidayCommandRepository;
import ead.leavebooking.calendar.infrastructure.BankHolidayJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.Month;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CalendarQueryServiceTests {

    @Autowired
    CalendarQueryService queries;

    @Autowired
    BankHolidayCommandRepository commandRepo;

    @BeforeEach
    void setup() {
        commandRepo.deleteAll();
        // Seed exactly what we need for the tests
        commandRepo.save(new BankHolidayJpa(LocalDate.of(2025, 5, 5), "Early May Bank Holiday")); // Mon
        commandRepo.save(new BankHolidayJpa(LocalDate.of(2025, 1, 1), "New Year's Day"));         // Wed
    }

    @Test
    @DisplayName("When calendar date range includes a weekend, only working days are subtracted")
    void countsBusinessDays_excludesWeekends() {
        // Week Mon–Fri in February 2025 with no holidays
        var start = LocalDate.of(2025, Month.FEBRUARY, 3); // Mon
        var end   = LocalDate.of(2025, Month.FEBRUARY, 9); // Sun
        assertThat(queries.countBusinessDays(start, end)).isEqualTo(5);
    }

    @Test
    @DisplayName("When calendar date range includes a bank holiday, only working days are subtracted")
    void countsBusinessDays_excludesConfiguredHolidays() {
        // Range includes 2025-05-05 bank holiday (Mon)
        var start = LocalDate.of(2025, Month.MAY, 2); // Fri
        var end   = LocalDate.of(2025, Month.MAY, 6); // Tue
        // Fri, Mon, Tue = 3 weekdays minus bank holiday => 2
        assertThat(queries.countBusinessDays(start, end)).isEqualTo(2);
    }

    @Test
    @DisplayName("isWorkingDay function works as expected")
    void isWorkingDay_falseOnWeekendAndHoliday_trueOtherwise() {
        assertThat(queries.isWorkingDay(LocalDate.of(2025, 5, 3))) // Sat
                .isFalse();
        assertThat(queries.isWorkingDay(LocalDate.of(2025, 5, 4))) // Sun
                .isFalse();
        assertThat(queries.isWorkingDay(LocalDate.of(2025, 5, 5))) // Bank holiday
                .isFalse();
        assertThat(queries.isWorkingDay(LocalDate.of(2025, 5, 6))) // Tue (working)
                .isTrue();
    }

    @Test
    @DisplayName("When a date is provided, calendar return the correct business year (April 1st start)")
    void businessYear_boundaryAtApril1() {
        var byMarch31 = queries.businessYearFor(LocalDate.of(2025, 3, 31));
        assertThat(byMarch31.startYear()).isEqualTo(2024);
        assertThat(byMarch31.startDate()).isEqualTo(LocalDate.of(2024, 4, 1));
        assertThat(byMarch31.endDate()).isEqualTo(LocalDate.of(2025, 3, 31));

        var byApril1 = queries.businessYearFor(LocalDate.of(2025, 4, 1));
        assertThat(byApril1.startYear()).isEqualTo(2025);
        assertThat(byApril1.startDate()).isEqualTo(LocalDate.of(2025, 4, 1));
        assertThat(byApril1.endDate()).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    @DisplayName("listAllHolidays method returns all holidays written in database")
    void listAllHolidays_returnsAllSeeded() {
        var all = queries.listAllHolidays();
        assertThat(all).extracting(v -> v.getDate())
                .containsExactlyInAnyOrder(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 5, 5));
    }

    @Test
    @DisplayName("listHolidaysForBusinessYear method returns all holidays written in database for a given business year")
    void listHolidaysForBusinessYear_filtersByWindow() {
        // BY 2025 => 2025-04-01 .. 2026-03-31; should include 2025-05-05 but not 2025-01-01
        var list = queries.listHolidaysForBusinessYear(2025);
        assertThat(list).extracting(v -> v.getDate())
                .contains(LocalDate.of(2025, 5, 5))
                .doesNotContain(LocalDate.of(2025, 1, 1));
    }
}
