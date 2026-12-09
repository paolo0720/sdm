package lab03_singleton;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Every test builds its own Leaderboard: no reset needed, any execution order works. */
class MatchTest {

    @Test
    void theWinnerGetsOneWin() {
        Leaderboard leaderboard = new Leaderboard();
        new Match("ann", "bob", leaderboard).finish("ann");
        assertEquals(1, leaderboard.winsOf("ann"));
    }

    @Test
    void twoMatchesGiveTwoWins() {
        Leaderboard leaderboard = new Leaderboard();
        new Match("ann", "bob", leaderboard).finish("ann");
        new Match("ann", "cid", leaderboard).finish("ann");
        assertEquals(2, leaderboard.winsOf("ann"));
    }

    @Test
    void theLoserGetsNoWin() {
        Leaderboard leaderboard = new Leaderboard();
        new Match("ann", "bob", leaderboard).finish("ann");
        assertEquals(0, leaderboard.winsOf("bob"));
    }

    @Test
    void anOutsiderCannotWinAndNothingIsRecorded() {
        Leaderboard leaderboard = new Leaderboard();
        Match match = new Match("ann", "bob", leaderboard);
        assertThrows(IllegalArgumentException.class, () -> match.finish("eve"));
        assertEquals(0, leaderboard.winsOf("eve"));
    }
}
