package it.units.sdm.termfrequency.executor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static it.units.sdm.termfrequency.TermFrequencyBuilder.countTerms;

public class ParallelAnalysis {

    static void main() throws ExecutionException, InterruptedException {
        long t0 = System.currentTimeMillis();
        List<String> books = List.of("TheReturnOfSherlockHolmes",
                "TheAdventuresOfSherlockHolmes",
                "TheCase-BookOfSherlockHolmes",
                "TheMemoriesOfSherlockHolmes",
                "HisLastBow");
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
        //try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Map<String, Integer>>> futures = new ArrayList<>();
            for (String book : books) {
                futures.add(executor.submit(() -> countTerms(book)));
            }

            HashMap<String, Integer> total = new HashMap<>();
            for (var future : futures) {
                future.get().forEach((term, n) -> total.merge(term, n, Integer::sum));
            }

            TreeMap<String, Integer> sorted = new TreeMap<>((o1, o2) -> total.get(o2) - total.get(o1) == 0 ? o1.compareTo(o2) : total.get(o2) - total.get(o1));
            sorted.putAll(total);

            long t1 = System.currentTimeMillis();
            System.out.println("Total time taken: " + (t1 - t0) + "ms");

            sorted.entrySet().stream()
                    .limit(5)
                    .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue()));

        }

    }
}
