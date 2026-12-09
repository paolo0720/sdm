package lab11_closed_seam;

import java.time.LocalTime;

public class SystemTimeSource implements TimeSource {
    @Override
    public LocalTime now() {
        return LocalTime.now();
    }
}
