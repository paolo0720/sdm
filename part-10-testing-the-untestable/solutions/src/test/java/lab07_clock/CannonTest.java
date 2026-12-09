package lab07_clock;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CannonTest {

    /** A clock that only moves when the test says so. */
    private static class FakeClock implements InstantSource {
        private Instant now = Instant.parse("2026-01-01T10:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        void advance(Duration d) {
            now = now.plus(d);
        }
    }

    private final FakeClock clock = new FakeClock();
    private final Cannon cannon = new Cannon(clock);

    @Test
    void theFirstShotIsAlwaysAllowed() {
        assertTrue(cannon.fire());
    }

    @Test
    void a299msGapIsTooShort() {
        cannon.fire();
        clock.advance(Duration.ofMillis(299));
        assertFalse(cannon.fire());
    }

    @Test
    void exactly300msIsEnough() {
        cannon.fire();
        clock.advance(Duration.ofMillis(300));
        assertTrue(cannon.fire());
    }

    @Test
    void aRefusedShotDoesNotRestartTheCooldown() {
        cannon.fire();
        clock.advance(Duration.ofMillis(200));
        assertFalse(cannon.fire());
        clock.advance(Duration.ofMillis(100));
        assertTrue(cannon.fire());
        assertEquals(2, cannon.shotsFired());
    }
}
