package lab11_closed_seam;

import java.time.LocalTime;

/** Someone already created an abstraction for the time of day... */
public interface TimeSource {
    LocalTime now();
}
