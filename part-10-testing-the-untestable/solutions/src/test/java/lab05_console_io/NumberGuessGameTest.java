package lab05_console_io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumberGuessGameTest {

    @Test
    void aWholeGameProducesTheExpectedTranscript() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        NumberGuessGame game = new NumberGuessGame(70, new ByteArrayInputStream("abc\n50\n80\n70\n".getBytes()), new PrintStream(out, true));

        assertEquals(3, game.play());
        assertEquals(List.of(
                "Your guess: Not a number",
                "Your guess: Too low",
                "Your guess: Too high",
                "Your guess: Correct in 3 attempts"), out.toString().lines().toList());
    }

    @Test
    void runningOutOfInputIsReportedClearly() {
        NumberGuessGame game = new NumberGuessGame(70, new ByteArrayInputStream("50\n".getBytes()), new PrintStream(new ByteArrayOutputStream()));
        assertThrows(IllegalStateException.class, game::play);
    }
}
