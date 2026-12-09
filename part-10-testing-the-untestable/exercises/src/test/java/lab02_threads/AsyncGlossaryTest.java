package lab02_threads;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testing the original AsyncGlossary: every test has to deal with a background thread.
 */
class AsyncGlossaryTest {

    /**
     * The obvious test, written as if lookUp were synchronous. Does it pass? Always?
     */
    @Disabled("Exercise: remove this annotation and run the test several times")
    @Test
    void findsCatImmediately() {
        List<String> found = new CopyOnWriteArrayList<>();      // the callback runs on another thread
        new AsyncGlossary().lookUp("cat", found::add);
        assertEquals("a small furry animal", found.getFirst());
    }

    /**
     * The usual second attempt: start the lookup, sleep, hope. It always waits 200 ms.
     */
    @Test
    void findsCatBySleeping() throws InterruptedException {
        List<String> found = new CopyOnWriteArrayList<>();      // the callback runs on another thread
        new AsyncGlossary().lookUp("cat", found::add);
        Thread.sleep(200);
        assertEquals("a small furry animal", found.getFirst());
    }

    /**
     * The best you can do without changing AsyncGlossary: the callback completes a future,
     * the test waits for it with a time limit and asserts on the test thread.
     */
    @Test
    void findsCat() throws Exception {
        CompletableFuture<String> found = new CompletableFuture<>();
        new AsyncGlossary().lookUp("cat", found::complete);
        assertEquals("a small furry animal", found.get(2, SECONDS));
    }

    // Now try the same for "unicorn". The exception is thrown on the other thread, the callback is never called,
    // and found.get(2, SECONDS) can only time out: the test cannot tell "error" from "slow".
}
