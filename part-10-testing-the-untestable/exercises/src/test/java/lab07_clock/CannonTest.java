package lab07_clock;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * This is how you are forced to test the original version. It passes... usually.
 * How long does it take? What happens on a slow, busy CI machine? How would you test "299 ms is still too early"?
 */
class CannonTest {

    @Test
    void cannotFireTwiceInARowButCanAfterTheCooldown() throws InterruptedException {
        Cannon cannon = new Cannon();
        assertTrue(cannon.fire());
        assertFalse(cannon.fire());
        Thread.sleep(310);
        assertTrue(cannon.fire());
    }
}
