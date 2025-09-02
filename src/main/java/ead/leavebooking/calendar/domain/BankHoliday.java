package ead.leavebooking.calendar.domain;

import ead.leavebooking.common.Entity;
import ead.leavebooking.common.Identity;

import java.time.LocalDate;

public class BankHoliday extends Entity {
    private final LocalDate date;
    private final String name;

    public BankHoliday(LocalDate date, String name) {
        super(new Identity("HOL-" + date)); // deterministic identity derived from date
        this.assertArgumentNotNull(date, "Holiday date required");
        this.assertArgumentNotBlank(name, "Holiday name required");
        this.date = date;
        this.name = name;
    }

    public LocalDate date() { return date; }
    public String name()    { return name; }
}
