package it.units.sdm.virtualthreads;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class TasksThatWait {

    Map<String, Long> download(int id) throws InterruptedException {
        Thread.sleep(1000);  // a slow network call
        return Map.of("book" + id, 1L);
    }

    void run(ExecutorService executor) throws Exception {
        long start = System.currentTimeMillis();
        try (executor) {
            List<Future<Map<String, Long>>> results = new ArrayList<>();
            for (int i = 0; i < 10_000; i++) {
                int id = i;
                results.add(executor.submit(() -> download(id)));
            }
            for (var result : results) {
                result.get();
            }
        }
        IO.println((System.currentTimeMillis() - start) / 1_000 + " s");
    }

    void main() throws Exception {
        run(Executors.newFixedThreadPool(100));
        run(Executors.newVirtualThreadPerTaskExecutor());
    }
}
