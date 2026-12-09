package lab09_network;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

/** Unit tests: the network is replaced by one-line fakes. */
class GameOverHandlerTest {

    @Test
    void anAcceptedScoreIsReported() {
        assertEquals("Score submitted!", new GameOverHandler((_, _) -> true).onGameOver("ann", 42));
    }

    @Test
    void aRejectedScoreIsReported() {
        assertEquals("Score rejected by the server", new GameOverHandler((_, _) -> false).onGameOver("ann", 42));
    }

    @Test
    void anUnreachableServerIsReported() {
        GameOverHandler handler = new GameOverHandler((_, _) -> {
            throw new IOException("connection refused");
        });
        assertEquals("Server unreachable, score not saved", handler.onGameOver("ann", 42));
    }

    @Test
    void aZeroScoreIsNeverSent() {
        GameOverHandler handler = new GameOverHandler((_, _) -> fail("the server must not be contacted"));
        assertEquals("No score to submit", handler.onGameOver("ann", 0));
    }
}
