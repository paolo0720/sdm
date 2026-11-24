package it.units.sdm.termfrequency.executor;

import java.util.concurrent.*;

public class ClosingExecutor {

    static void main() throws ExecutionException, InterruptedException, TimeoutException {
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            Future<Integer> answer = executor.submit(() -> 6 * 7);
            IO.println("The answer is " + answer.get(1, TimeUnit.SECONDS));
        }
    }
}
