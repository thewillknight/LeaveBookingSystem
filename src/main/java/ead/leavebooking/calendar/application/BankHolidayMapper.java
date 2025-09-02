package ead.leavebooking.calendar.application;

import ead.leavebooking.calendar.domain.BankHoliday;
import ead.leavebooking.calendar.infrastructure.BankHolidayJpa;

//Mapper for JPA to domain and vice versa
public final class BankHolidayMapper {
    private BankHolidayMapper() {}

    public static BankHoliday toDomain(BankHolidayJpa jpa) {
        return new BankHoliday(jpa.getDate(), jpa.getName());
    }

    public static BankHolidayJpa toJpa(BankHoliday domain) {
        return new BankHolidayJpa(domain.date(), domain.name());
    }
}
