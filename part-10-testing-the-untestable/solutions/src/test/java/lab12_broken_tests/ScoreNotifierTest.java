package lab12_broken_tests;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreNotifierTest {

    /** Direct executor: listeners run on the test thread, so assertions and order are deterministic. */
    private final ScoreNotifier notifier = new ScoreNotifier(Runnable::run);

    @Test
    void listenersReceiveTheScore() {
        List<Integer> received = new ArrayList<>();
        notifier.addListener(received::add);
        notifier.publish(10);
        assertEquals(List.of(10), received);           // asserted on the test thread
    }

    @Test
    void allListenersAreCalled() {
        List<String> calls = new ArrayList<>();
        notifier.addListener(score -> calls.add("first " + score));
        notifier.addListener(score -> calls.add("second " + score));
        notifier.publish(5);
        assertEquals(List.of("first 5", "second 5"), calls);
    }

    @Test
    void scoresArriveInPublishingOrder() {
        List<Integer> received = new ArrayList<>();
        notifier.addListener(received::add);
        notifier.publish(1);
        notifier.publish(2);
        assertEquals(List.of(1, 2), received);
    }

    @Test
    void theScoreIsPrinted() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        new ConsoleScoreListener(new PrintStream(buffer, true)).accept(7);
        assertEquals(List.of("New score: 7"), buffer.toString().lines().toList());   // exact, no global state touched
    }
}
