package ead.leavebooking.calendar.ui.DTOs;

import java.time.LocalDate;

public record BankHolidayResponse(LocalDate date, String name) {}