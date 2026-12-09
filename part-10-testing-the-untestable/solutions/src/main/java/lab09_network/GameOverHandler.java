package lab09_network;

import java.io.IOException;

/**
 * At the end of a game, submits the score and returns the message to show to the player.
 * Production: new GameOverHandler(new SocketScoreService("scores.example.org", 4444, Duration.ofSeconds(2)))
 */
public class GameOverHandler {
    private final ScoreService scores;

    public GameOverHandler(ScoreService scores) {
        this.scores = scores;
    }

    public String onGameOver(String player, int score) {
        if (score <= 0) {
            return "No score to submit";
        }
        try {
            return scores.submit(player, score) ? "Score submitted!" : "Score rejected by the server";
        } catch (IOException e) {
            return "Server unreachable, score not saved";
        }
    }
}
