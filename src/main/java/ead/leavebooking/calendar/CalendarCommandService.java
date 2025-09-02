package ead.leavebooking.calendar;

import ead.leavebooking.calendar.domain.BankHoliday;
import ead.leavebooking.calendar.infrastructure.BankHolidayCommandRepository;
import ead.leavebooking.calendar.infrastructure.BankHolidayJpa;
import ead.leavebooking.calendar.application.BankHolidayMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CalendarCommandService {

    private final BankHolidayCommandRepository repo;

    public CalendarCommandService(BankHolidayCommandRepository repo) {
        this.repo = repo;
    }

    public BankHoliday addBankHoliday(LocalDate date, String name) {
        if (repo.existsById(date)) throw new IllegalStateException("Holiday already exists for: " + date);
        var domain = new BankHoliday(date, name);             // assertions in ctor
        BankHolidayJpa saved = repo.save(BankHolidayMapper.toJpa(domain));
        return BankHolidayMapper.toDomain(saved);
    }

    public boolean removeBankHoliday(LocalDate date) {
        if (!repo.existsById(date)) return false;
        repo.deleteById(date);
        return true;
    }
}
