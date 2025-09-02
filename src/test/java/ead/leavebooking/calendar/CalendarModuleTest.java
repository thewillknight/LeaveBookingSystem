package ead.leavebooking.calendar;

import ead.leavebooking.LeaveBookingSystemApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class CalendarModuleTest {

    @Test
    void verifiesModularStructure() {
        // Build the module graph from your Spring Boot app’s root package
        ApplicationModules modules = ApplicationModules.of(LeaveBookingSystemApplication.class);

        // Fails the test if there are illegal dependencies or cycles
        modules.verify();

        // Print discovered modules
        modules.forEach(m -> System.out.println("Module: " + m.getName()));
    }
}
