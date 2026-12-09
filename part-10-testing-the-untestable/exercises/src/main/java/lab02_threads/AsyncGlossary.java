package lab02_threads;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Looks up the definition of a word. The lookup runs in the background and the definition is handed
 * to the callback when it is ready. Unknown words are an error.
 */
public class AsyncGlossary {
    private final Map<String, String> definitions = Map.of(
            "cat", "a small furry animal",
            "dog", "a loyal furry animal");

    public void lookUp(String word, Consumer<String> onFound) {
        new Thread(() -> {
            String definition = definitions.get(word);
            if (definition == null) {
                throw new IllegalArgumentException("Unknown word: " + word);
            }
            onFound.accept(definition);
        }).start();
    }
}
