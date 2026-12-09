package lab06_game_loop;

/**
 * The simulation, one step at a time. It does not know about timers, threads or Swing:
 * whoever owns the clock calls tick().
 */
public class BouncingBall {
    private int maxX;
    private int maxY;
    private int x;
    private int y;
    private int vx;
    private int vy;
    private int bounces = 0;

    /** maxX/maxY are the largest legal coordinates (box size minus ball size). */
    public BouncingBall(int maxX, int maxY, int x, int y, int vx, int vy) {
        this.maxX = maxX;
        this.maxY = maxY;
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    /** Changes the box (e.g. the window was resized). A ball left outside is moved back onto the nearest edge. */
    public void resizeBox(int maxX, int maxY) {
        this.maxX = Math.max(0, maxX);
        this.maxY = Math.max(0, maxY);
        x = Math.min(x, this.maxX);
        y = Math.min(y, this.maxY);
    }

    public void tick() {
        x += vx;
        y += vy;
        if (x < 0) {
            x = -x;
            vx = -vx;
            bounces++;
        } else if (x > maxX) {
            x = 2 * maxX - x;
            vx = -vx;
            bounces++;
        }
        if (y < 0) {
            y = -y;
            vy = -vy;
            bounces++;
        } else if (y > maxY) {
            y = 2 * maxY - y;
            vy = -vy;
            bounces++;
        }
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int bounces() {
        return bounces;
    }
}
