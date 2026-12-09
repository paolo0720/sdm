package lab02_threads;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinPool;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AsyncGlossaryTest {

    /** Runnable::run executes the task immediately, on the test thread. */
    private final AsyncGlossary syncGlossary = new AsyncGlossary(Runnable::run);

    @Test
    void findsTheDefinitionOfAKnownWord() {
        List<String> found = new ArrayList<>();
        syncGlossary.lookUp("cat", found::add);
        assertEquals(List.of("a small furry animal"), found);
    }

    @Test
    void anUnknownWordIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> syncGlossary.lookUp("unicorn", definition -> { }));
    }

    /** With a real background thread: wait for the result with a time limit, never sleep. */
    @Test
    void worksOnARealBackgroundThreadToo() throws Exception {
        AsyncGlossary background = new AsyncGlossary(ForkJoinPool.commonPool());
        CompletableFuture<String> found = new CompletableFuture<>();
        background.lookUp("dog", found::complete);
        assertEquals("a loyal furry animal", found.get(2, SECONDS));
    }
}
