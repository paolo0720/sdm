package lab03_singleton;

import java.util.HashMap;
import java.util.Map;

/** Counts wins per player. There is only ever one leaderboard... or is there? */
public final class Leaderboard {
    private static final Leaderboard INSTANCE = new Leaderboard();
    private final Map<String, Integer> wins = new HashMap<>();

    private Leaderboard() {
    }

    public static Leaderboard getInstance() {
        return INSTANCE;
    }

    public void recordWin(String player) {
        wins.merge(player, 1, Integer::sum);
    }

    public int winsOf(String player) {
        return wins.getOrDefault(player, 0);
    }
}
