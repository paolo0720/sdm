package lab02_threads;

import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Looks up the definition of a word. The class decides *what* to do;
 * the injected Executor decides *where and when* it runs.
 * <pre>
 * production: new AsyncGlossary(Executors.newSingleThreadExecutor())
 * tests:      new AsyncGlossary(Runnable::run)     // runs immediately, on the test thread
 * </pre>
 */
public class AsyncGlossary {
    private final Map<String, String> definitions = Map.of(
            "cat", "a small furry animal",
            "dog", "a loyal furry animal");
    private final Executor executor;

    public AsyncGlossary(Executor executor) {
        this.executor = executor;
    }

    public void lookUp(String word, Consumer<String> onFound) {
        executor.execute(() -> {
            String definition = definitions.get(word);
            if (definition == null) {
                throw new IllegalArgumentException("Unknown word: " + word);
            }
            onFound.accept(definition);
        });
    }
}
