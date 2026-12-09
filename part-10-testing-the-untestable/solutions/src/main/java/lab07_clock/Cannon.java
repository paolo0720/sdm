package lab07_clock;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;

/**
 * A cannon that can fire at most once every 300 ms. A refused shot does not restart the cooldown.
 * Production: new Cannon(InstantSource.system()), or a java.time.Clock (a Clock is an InstantSource).
 */
public class Cannon {
    static final Duration COOLDOWN = Duration.ofMillis(300);

    private final InstantSource clock;
    private Instant lastShot = null;
    private int shotsFired = 0;

    public Cannon(InstantSource clock) {
        this.clock = clock;
    }

    public boolean fire() {
        Instant now = clock.instant();
        if (lastShot != null && Duration.between(lastShot, now).compareTo(COOLDOWN) < 0) {
            return false;
        }
        lastShot = now;
        shotsFired++;
        return true;
    }

    public int shotsFired() {
        return shotsFired;
    }
}
