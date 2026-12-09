package lab03_singleton;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Each test passes when run on its own. Remove @Disabled and run the whole class: one fails. Which one, and why? */
@Disabled("Exercise: remove this annotation and run the whole class")
class MatchTest {

    @Test
    void theWinnerGetsOneWin() {
        new Match("ann", "bob").finish("ann");
        assertEquals(1, Leaderboard.getInstance().winsOf("ann"));
    }

    @Test
    void twoMatchesGiveTwoWins() {
        new Match("ann", "bob").finish("ann");
        new Match("ann", "cid").finish("ann");
        assertEquals(2, Leaderboard.getInstance().winsOf("ann"));
    }
}
