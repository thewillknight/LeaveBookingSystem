package ead.leavebooking.calendar.ui;

import ead.leavebooking.calendar.domain.BankHoliday;
import ead.leavebooking.calendar.infrastructure.BankHolidayQueryRepository;
import ead.leavebooking.calendar.ui.DTOs.BankHolidayResponse;

//Converts Domain/Projection objects to ui DTOs
public final class BankHolidayWebMapper {
    private BankHolidayWebMapper() {}

    public static BankHolidayResponse toResponse(BankHoliday domain) {
        return new BankHolidayResponse(domain.date(), domain.name());
    }

    public static BankHolidayResponse toResponse(BankHolidayQueryRepository.BankHolidayView view) {
        return new BankHolidayResponse(view.getDate(), view.getName());
    }
}