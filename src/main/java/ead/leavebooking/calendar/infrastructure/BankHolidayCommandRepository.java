package ead.leavebooking.calendar.infrastructure;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BankHolidayCommandRepository extends CrudRepository<BankHolidayJpa, LocalDate> {

    // Single-day lookup (you can also use CrudRepository#findById)
    @Query("select h from bankHoliday h where h.date = :date")
    Optional<BankHolidayJpa> findByDateExact(@Param("date") LocalDate date);

    // Range lookup
    @Query("select h from bankHoliday h where h.date between :start and :end")
    List<BankHolidayJpa> findBetween(@Param("start") LocalDate startInclusive,
                                 @Param("end") LocalDate endInclusive);
}
