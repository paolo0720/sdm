package lab12_broken_tests;

import java.io.PrintStream;
import java.util.function.IntConsumer;

/** Prints every new score — to the stream it was given (System.out in production). */
public class ConsoleScoreListener implements IntConsumer {
    private final PrintStream out;

    public ConsoleScoreListener(PrintStream out) {
        this.out = out;
    }

    @Override
    public void accept(int score) {
        out.println("New score: " + score);
    }
}
