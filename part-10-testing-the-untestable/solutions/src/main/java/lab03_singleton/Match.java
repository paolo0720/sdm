package lab03_singleton;

public class Match {
    private final String playerA;
    private final String playerB;
    private final Leaderboard leaderboard;

    public Match(String playerA, String playerB, Leaderboard leaderboard) {
        this.playerA = playerA;
        this.playerB = playerB;
        this.leaderboard = leaderboard;
    }

    public void finish(String winner) {
        if (!winner.equals(playerA) && !winner.equals(playerB)) {
            throw new IllegalArgumentException(winner + " did not play this match");
        }
        leaderboard.recordWin(winner);
    }
}
