package ead.leavebooking.calendar.ui;

import ead.leavebooking.calendar.infrastructure.BankHolidayCommandRepository;
import ead.leavebooking.calendar.infrastructure.BankHolidayJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CalendarControllerIntegrationTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    BankHolidayCommandRepository commandRepo;

    @BeforeEach
    void setup() {
        commandRepo.deleteAll();
        commandRepo.save(new BankHolidayJpa(LocalDate.of(2025, 5, 5), "Early May Bank Holiday"));
    }

    @Test
    @DisplayName("Accurate amount of business days are returned from date range")
    void getBusinessDays_works() throws Exception {
        mvc.perform(get("/api/calendar/business-days")
                        .param("start", "2025-05-02")
                        .param("end", "2025-05-06"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.start").value("2025-05-02"))
                .andExpect(jsonPath("$.end").value("2025-05-06"))
                // Fri, Mon, Tue = 3 weekdays minus bank holiday (Mon) -> 2
                .andExpect(jsonPath("$.businessDays").value(2));
    }

    @Test
    @DisplayName("Correct business year is returned for a given date")
    void getBusinessYear_defaultAndForDate() throws Exception {
        mvc.perform(get("/api/calendar/business-year")
                        .param("date", "2025-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startYear").value(2024))
                .andExpect(jsonPath("$.startDate").value("2024-04-01"))
                .andExpect(jsonPath("$.endDate").value("2025-03-31"));

        mvc.perform(get("/api/calendar/business-year")
                        .param("date", "2025-04-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startYear").value(2025))
                .andExpect(jsonPath("$.startDate").value("2025-04-01"))
                .andExpect(jsonPath("$.endDate").value("2026-03-31"));
    }

    @Test
    @DisplayName("Correct list of holidays is returned")
    void listAllHolidays_showsSeededOnes() throws Exception {
        mvc.perform(get("/api/calendar/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].date").value("2025-05-05"))
                .andExpect(jsonPath("$[0].name").value("Early May Bank Holiday"));
    }

    @Test
    @DisplayName("Correct list of holidays is returned for a given business year")
    void listHolidaysForBusinessYear_filters() throws Exception {
        // Add another holiday in Jan 2025 (outside BY 2025)
        commandRepo.save(new BankHolidayJpa(LocalDate.of(2025, 1, 1), "New Year's Day"));
        mvc.perform(get("/api/calendar/holidays/business-year/{startYear}", 2025))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].date", everyItem(anyOf(
                        equalTo("2025-05-05") // only May 5th expected from our data
                ))));
    }

    @Test
    @DisplayName("New holiday can be added and deleted")
    void addAndDeleteHoliday() throws Exception {
        // Create holiday
        mvc.perform(post("/api/calendar/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                     {"date":"2025-12-25","name":"Christmas Day"}
                     """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/calendar/holidays/2025-12-25"))
                .andExpect(jsonPath("$.date").value("2025-12-25"))
                .andExpect(jsonPath("$.name").value("Christmas Day"));

        // Verify listing shows it
        mvc.perform(get("/api/calendar/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].date", hasItem("2025-12-25")));

        // Delete it
        mvc.perform(delete("/api/calendar/holidays/{date}", "2025-12-25"))
                .andExpect(status().isNoContent());

        // Delete again -> 404
        mvc.perform(delete("/api/calendar/holidays/{date}", "2025-12-25"))
                .andExpect(status().isNotFound());
    }
}
