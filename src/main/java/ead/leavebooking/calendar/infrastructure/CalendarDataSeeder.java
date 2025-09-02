package ead.leavebooking.calendar.infrastructure;

import ead.leavebooking.calendar.domain.BankHoliday;
import ead.leavebooking.calendar.application.BankHolidayMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class CalendarDataSeeder {

    @Bean
    CommandLineRunner seedHolidays(BankHolidayCommandRepository repo) {
        return args -> {
            if (repo.count() > 0) return;

            var domain = List.of(
                    new BankHoliday(LocalDate.of(2025, 1, 1), "New Year's Day"),
                    new BankHoliday(LocalDate.of(2025, 4, 18), "Good Friday"),
                    new BankHoliday(LocalDate.of(2025, 4, 21), "Easter Monday"),
                    new BankHoliday(LocalDate.of(2025, 5, 5), "Early May Bank Holiday")
            );

            repo.saveAll(domain.stream().map(BankHolidayMapper::toJpa).toList());
        };
    }
}
