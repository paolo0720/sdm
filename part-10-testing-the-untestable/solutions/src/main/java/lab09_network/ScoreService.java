package lab09_network;

import java.io.IOException;

/** What the game needs from the outside world — in the game's own words, not in terms of sockets. */
public interface ScoreService {
    /** @return true if the score was accepted. */
    boolean submit(String player, int score) throws IOException;
}
