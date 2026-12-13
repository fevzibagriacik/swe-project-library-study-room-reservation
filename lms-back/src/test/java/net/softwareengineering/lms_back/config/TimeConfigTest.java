package net.softwareengineering.lms_back.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.ZoneId;

import org.junit.jupiter.api.Test;

// Assumption A-01: "now" and "today" are taken from the library's local clock, whatever the
// time zone of the server (a Docker container usually runs in UTC).
class TimeConfigTest {

    @Test
    void clockUsesTheLibraryTimeZone() {
        assertEquals(ZoneId.of("Europe/Istanbul"), new TimeConfig().clock().getZone());
    }
}
