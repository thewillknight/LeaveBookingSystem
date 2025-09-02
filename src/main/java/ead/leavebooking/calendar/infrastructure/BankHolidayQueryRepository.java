package ead.leavebooking.calendar.infrastructure;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;


import java.time.LocalDate;
import java.util.List;

/** Read-only repo for CQRS query side*/
@org.springframework.stereotype.Repository
public interface BankHolidayQueryRepository extends Repository<BankHolidayJpa, LocalDate> {

    interface BankHolidayView {
        LocalDate getDate();
        String getName();
    }

    @Query("select h.date as date, h.name as name from bankHoliday h")
    List<BankHolidayView> findAllViews();

    @Query("select h.date as date, h.name as name from bankHoliday h where h.date between :start and :end")
    List<BankHolidayView> findViewsBetween(@Param("start") LocalDate startInclusive,
                                       @Param("end") LocalDate endInclusive);
}
