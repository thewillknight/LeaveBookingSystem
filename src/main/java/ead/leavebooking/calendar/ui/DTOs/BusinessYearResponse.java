package ead.leavebooking.calendar.ui.DTOs;

import java.time.LocalDate;

public record BusinessYearResponse(int startYear, LocalDate startDate, LocalDate endDate) {}