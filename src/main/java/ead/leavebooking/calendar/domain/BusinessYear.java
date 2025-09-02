package ead.leavebooking.calendar.domain;

import ead.leavebooking.common.ValueObject;

import java.time.LocalDate;
import java.time.Month;

public final class BusinessYear extends ValueObject {
    private final int startYear; // e.g., 2025 for [2025-04-01 .. 2026-03-31]

    public BusinessYear(int startYear) {
        this.startYear = startYear;
    }

    public int startYear() { return startYear; }
    public LocalDate startDate() { return LocalDate.of(startYear, Month.APRIL, 1); }
    public LocalDate endDate()   { return LocalDate.of(startYear + 1, Month.MARCH, 31); }

    public static BusinessYear forDate(LocalDate date) {
        var boundary = LocalDate.of(date.getYear(), Month.APRIL, 1);
        int sy = date.isBefore(boundary) ? date.getYear() - 1 : date.getYear();
        return new BusinessYear(sy);
    }
}
