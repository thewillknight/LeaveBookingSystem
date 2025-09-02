package ead.leavebooking.shared.time;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class TimeConfig {
    public static final String ZONE = "Europe/London";

    @Bean ZoneId zoneId() { return ZoneId.of(ZONE); }

    @Bean Clock clock(ZoneId zoneId) { return Clock.system(zoneId); }
}
