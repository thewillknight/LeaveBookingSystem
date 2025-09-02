package ead.leavebooking.calendar.ui.DTOs;

import java.time.LocalDate;

public record BusinessDaysResponse(LocalDate start, LocalDate end, int businessDays) {}