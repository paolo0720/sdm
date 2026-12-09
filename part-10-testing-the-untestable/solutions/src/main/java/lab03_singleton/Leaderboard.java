package lab03_singleton;

import java.util.HashMap;
import java.util.Map;

/** A plain object. The application creates one in main() and passes it to whoever needs it. */
public class Leaderboard {
    private final Map<String, Integer> wins = new HashMap<>();

    public void recordWin(String player) {
        wins.merge(player, 1, Integer::sum);
    }

    public int winsOf(String player) {
        return wins.getOrDefault(player, 0);
    }
}
