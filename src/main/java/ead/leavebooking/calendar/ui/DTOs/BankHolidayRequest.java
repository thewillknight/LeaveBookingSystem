package ead.leavebooking.calendar.ui.DTOs;

import java.time.LocalDate;

public record BankHolidayRequest(LocalDate date, String name) {}