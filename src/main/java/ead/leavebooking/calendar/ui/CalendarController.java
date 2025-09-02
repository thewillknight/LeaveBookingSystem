package ead.leavebooking.calendar.web;

import ead.leavebooking.calendar.CalendarCommandService;
import ead.leavebooking.calendar.CalendarQueryService;
import ead.leavebooking.calendar.ui.DTOs.BusinessDaysResponse;
import ead.leavebooking.calendar.ui.DTOs.BusinessYearResponse;
import ead.leavebooking.calendar.ui.DTOs.BankHolidayRequest;
import ead.leavebooking.calendar.ui.DTOs.BankHolidayResponse;
import ead.leavebooking.calendar.ui.BankHolidayWebMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarQueryService queries;
    private final CalendarCommandService commands;

    public CalendarController(CalendarQueryService queries, CalendarCommandService commands) {
        this.queries = queries;
        this.commands = commands;
    }

    // --- queries ---

    @GetMapping("/business-days")
    public BusinessDaysResponse count(
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate end) {
        return new BusinessDaysResponse(start, end, queries.countBusinessDays(start, end));
    }

    @GetMapping("/business-year")
    public BusinessYearResponse businessYear(
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate date) {
        var by = (date == null) ? queries.currentBusinessYear() : queries.businessYearFor(date);
        return new BusinessYearResponse(by.startYear(), by.startDate(), by.endDate());
    }

    @GetMapping("/holidays")
    public List<BankHolidayResponse> listAllHolidays() {
        return queries.listAllHolidays().stream()
                .map(BankHolidayWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/holidays/business-year/{startYear}")
    public List<BankHolidayResponse> listHolidaysForBusinessYear(@PathVariable int startYear) {
        return queries.listHolidaysForBusinessYear(startYear).stream()
                .map(BankHolidayWebMapper::toResponse)
                .toList();
    }

    // --- commands ---

    @PostMapping("/holidays")
    public ResponseEntity<BankHolidayResponse> addHoliday(@RequestBody BankHolidayRequest req) {
        var saved = commands.addBankHoliday(req.date(), req.name());
        var body = BankHolidayWebMapper.toResponse(saved);
        return ResponseEntity.created(URI.create("/api/calendar/holidays/" + saved.date()))
                .body(body);
    }

    @DeleteMapping("/holidays/{date}")
    public ResponseEntity<Void> removeHoliday(@PathVariable @DateTimeFormat(iso = ISO.DATE) LocalDate date) {
        return commands.removeBankHoliday(date) ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
