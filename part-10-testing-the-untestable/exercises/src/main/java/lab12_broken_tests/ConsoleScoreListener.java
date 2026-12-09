package lab12_broken_tests;

import java.util.function.IntConsumer;

/** Prints every new score. */
public class ConsoleScoreListener implements IntConsumer {
    @Override
    public void accept(int score) {
        System.out.println("New score: " + score);
    }
}
