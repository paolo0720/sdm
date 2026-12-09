package lab10_files;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Remove @Disabled and run this test twice. Then look at the project folder.
 * What happens if you run it from the IDE instead of Gradle? And when two tests use the file?
 */
@Disabled("Exercise: remove this annotation and run the test twice")
class HighScoresTest {

    @Test
    void bestScoresComeFirst() throws Exception {
        HighScores scores = new HighScores();
        scores.add("ann", 10);
        scores.add("bob", 30);
        assertEquals(List.of("bob 30", "ann 10"), scores.top(2));
    }
}
