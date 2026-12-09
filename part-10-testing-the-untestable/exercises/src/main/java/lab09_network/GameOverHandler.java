package lab09_network;

import java.io.IOException;

/** At the end of a game, submits the score and returns the message to show to the player. */
public class GameOverHandler {
    private final HighScoreClient client = new HighScoreClient();

    public String onGameOver(String player, int score) {
        if (score <= 0) {
            return "No score to submit";
        }
        try {
            return client.submit(player, score) ? "Score submitted!" : "Score rejected by the server";
        } catch (IOException e) {
            return "Server unreachable, score not saved";
        }
    }
}
