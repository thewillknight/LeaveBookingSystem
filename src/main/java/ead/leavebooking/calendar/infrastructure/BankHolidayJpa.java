package ead.leavebooking.calendar.infrastructure;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity(name = "bankHoliday")
@Table(name = "bankHoliday")
@ToString
@Getter
@Setter
public class BankHolidayJpa {

    @Id
    @Column(name = "date", nullable = false)
    private LocalDate date;   // natural key for simplicity

    @Column(name = "name", nullable = false)
    private String name;

    protected BankHolidayJpa(){}

    public BankHolidayJpa(LocalDate date, String name) {
        this.date = date;
        this.name = name;
    }

    public BankHolidayJpa BankHolidayJpaOf(LocalDate date, String name) {
        return new BankHolidayJpa(date, name);
    }
}
