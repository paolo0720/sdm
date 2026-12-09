package lab12_broken_tests;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * All of these tests are green (or skipped). Every one of them is broken.
 * For each test: what is wrong, and how would you rewrite it?
 */
class ScoreNotifierTest {

    @Test
    void listenersReceiveTheScore() {
        ScoreNotifier notifier = new ScoreNotifier(Executors.newSingleThreadExecutor());
        notifier.addListener(score -> assertEquals(99, score));   // 99?! We publish 10. Why is this test green?
        notifier.publish(10);
    }

    @Test
    void allListenersAreCalled() throws InterruptedException {
        ScoreNotifier notifier = new ScoreNotifier(Executors.newCachedThreadPool());
        List<Integer> received = new ArrayList<>();
        notifier.addListener(received::add);
        notifier.addListener(received::add);
        notifier.publish(5);
        Thread.sleep(200);
        assertEquals(2, received.size());
    }

    @Test
    void theScoreIsPrinted() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        new ConsoleScoreListener().accept(7);
        assertTrue(buffer.toString().contains("7"));
    }

    @Disabled("fails sometimes on CI")
    @Test
    void scoresArriveInPublishingOrder() throws InterruptedException {
        ScoreNotifier notifier = new ScoreNotifier(Executors.newCachedThreadPool());
        List<Integer> received = new ArrayList<>();
        notifier.addListener(received::add);
        notifier.publish(1);
        notifier.publish(2);
        Thread.sleep(100);
        assertEquals(List.of(1, 2), received);
    }
}
