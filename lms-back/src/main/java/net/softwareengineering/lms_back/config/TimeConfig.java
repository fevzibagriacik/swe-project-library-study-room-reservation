package net.softwareengineering.lms_back.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import net.softwareengineering.lms_back.rules.BookingTimeRules;

// The time rules depend on "now" (REQ-S-07, REQ-S-08). The clock is a bean so that tests can
// replace it with a fixed clock. Assumption A-01: "today" is the day in the library's local clock.
@Configuration
public class TimeConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public BookingTimeRules bookingTimeRules(Clock clock) {
        return new BookingTimeRules(clock);
    }
}
