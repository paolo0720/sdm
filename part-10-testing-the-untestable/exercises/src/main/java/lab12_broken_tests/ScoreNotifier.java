package lab12_broken_tests;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.function.IntConsumer;

/** Tells every listener about a new score. The production code is fine: the *tests* are the exercise. */
public class ScoreNotifier {
    private final Executor executor;
    private final List<IntConsumer> listeners = new CopyOnWriteArrayList<>();

    public ScoreNotifier(Executor executor) {
        this.executor = executor;
    }

    public void addListener(IntConsumer listener) {
        listeners.add(listener);
    }

    public void publish(int score) {
        for (IntConsumer listener : listeners) {
            executor.execute(() -> listener.accept(score));
        }
    }
}
