package net.softwareengineering.lms_back;

import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

// Controlled exercise: fails on purpose to show that a failed check stops the packaging.
class ControlledFailureTest {

    @Test
    void failsOnPurpose() {
        fail("Controlled exercise: deliberate failure");
    }
}