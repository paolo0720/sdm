package lab07_clock;

/** A cannon that can fire at most once every 300 ms. A refused shot does not restart the cooldown. */
public class Cannon {
    private static final long COOLDOWN_MS = 300;

    private long lastShot = 0;
    private int shotsFired = 0;

    public boolean fire() {
        long now = System.currentTimeMillis();
        if (now - lastShot < COOLDOWN_MS) {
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
