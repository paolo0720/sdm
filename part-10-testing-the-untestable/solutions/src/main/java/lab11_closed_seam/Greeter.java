package lab11_closed_seam;

/** "Good morning" before 12:00, "Good afternoon" before 18:00, "Good evening" otherwise. */
public class Greeter {
    private final TimeSource time;

    /** The seam is finally open: the caller decides where the time comes from. */
    public Greeter(TimeSource time) {
        this.time = time;
    }

    public String greet(String name) {
        int hour = time.now().getHour();
        if (hour < 12) {
            return "Good morning, " + name;
        }
        if (hour < 18) {
            return "Good afternoon, " + name;
        }
        return "Good evening, " + name;
    }
}
