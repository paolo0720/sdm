package lab11_closed_seam;

import java.time.LocalTime;

public interface TimeSource {
    LocalTime now();
}
