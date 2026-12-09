package lab03_singleton;

public class Match {
    private final String playerA;
    private final String playerB;

    public Match(String playerA, String playerB) {
        this.playerA = playerA;
        this.playerB = playerB;
    }

    public void finish(String winner) {
        if (!winner.equals(playerA) && !winner.equals(playerB)) {
            throw new IllegalArgumentException(winner + " did not play this match");
        }
        Leaderboard.getInstance().recordWin(winner);
    }
}
