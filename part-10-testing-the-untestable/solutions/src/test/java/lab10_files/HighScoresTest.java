package lab10_files;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Each test gets a fresh, empty directory that JUnit deletes afterwards. */
class HighScoresTest {

    @TempDir
    Path dir;

    @Test
    void noFileMeansNoScores() throws Exception {
        assertEquals(List.of(), new HighScores(dir.resolve("scores.txt")).top(3));
    }

    @Test
    void bestScoresComeFirst() throws Exception {
        HighScores scores = new HighScores(dir.resolve("scores.txt"));
        scores.add("ann", 10);
        scores.add("bob", 30);
        assertEquals(List.of("bob 30", "ann 10"), scores.top(2));
    }

    @Test
    void onlyTheRequestedNumberIsReturned() throws Exception {
        HighScores scores = new HighScores(dir.resolve("scores.txt"));
        scores.add("ann", 10);
        scores.add("bob", 30);
        scores.add("cid", 20);
        assertEquals(List.of("bob 30"), scores.top(1));
    }

    @Test
    void scoresSurviveARestart() throws Exception {
        Path file = dir.resolve("scores.txt");
        new HighScores(file).add("ann", 10);
        assertEquals(List.of("ann 10"), new HighScores(file).top(5));
    }
}
