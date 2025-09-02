package ead.leavebooking.calendar;

import ead.leavebooking.calendar.infrastructure.BankHolidayCommandRepository;
import ead.leavebooking.calendar.infrastructure.BankHolidayJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class CalendarCommandServiceTests {

    @Autowired
    CalendarCommandService commands;

    @Autowired
    BankHolidayCommandRepository commandRepo;

    @BeforeEach
    void setup() {
        commandRepo.deleteAll();
        commandRepo.save(new BankHolidayJpa(LocalDate.of(2025, 12, 25), "Christmas Day"));
    }

    @Test
    @DisplayName("Confirm new bank holiday is added to database")
    void addBankHoliday_succeedsForNewDate() {
        var saved = commands.addBankHoliday(LocalDate.of(2025, 12, 26), "Boxing Day (observed)");
        assertThat(saved.date()).isEqualTo(LocalDate.of(2025, 12, 26));
        assertThat(saved.name()).isEqualTo("Boxing Day (observed)");
        assertThat(commandRepo.existsById(LocalDate.of(2025, 12, 26))).isTrue();
    }

    @Test
    @DisplayName("Confirm duplicate bank holiday date throws exception")
    void addBankHoliday_throwsIfDuplicateDate() {
        assertThatThrownBy(() ->
                commands.addBankHoliday(LocalDate.of(2025, 12, 25), "Duplicate Christmas"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    @DisplayName("Confirm bank holiday is removed from database")
    void removeBankHoliday_returnsTrueWhenDeleted() {
        var result = commands.removeBankHoliday(LocalDate.of(2025, 12, 25));
        assertThat(result).isTrue();
        assertThat(commandRepo.existsById(LocalDate.of(2025, 12, 25))).isFalse();
    }

    @Test
    @DisplayName("Confirm bank holiday removal throws false if not found in database")
    void removeBankHoliday_returnsFalseWhenNotFound() {
        var result = commands.removeBankHoliday(LocalDate.of(2025, 1, 1));
        assertThat(result).isFalse();
    }
}
