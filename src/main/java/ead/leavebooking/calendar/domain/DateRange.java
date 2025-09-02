package ead.leavebooking.calendar.domain;

import ead.leavebooking.common.ValueObject;

import java.time.LocalDate;

public final class DateRange extends ValueObject {
    private final LocalDate start; // inclusive
    private final LocalDate end;   // inclusive

    public DateRange(LocalDate start, LocalDate end) {
        assertArgumentNotNull(start, "start required");
        assertArgumentNotNull(end, "end required");
        assertArgumentTrue(!end.isBefore(start), "end must be on/after start");
        this.start = start;
        this.end = end;
    }

    public LocalDate start() { return start; }
    public LocalDate end()   { return end; }

    public boolean overlaps(DateRange other) {
        return !this.end.isBefore(other.start) && !other.end.isBefore(this.start);
    }
}
