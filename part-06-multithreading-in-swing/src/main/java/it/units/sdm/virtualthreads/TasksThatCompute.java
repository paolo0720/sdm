package it.units.sdm.virtualthreads;

import it.units.sdm.termfrequency.TermFrequencyBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executors;

public class TasksThatCompute {

    private static String read(String title) throws IOException {
        try (InputStream resourceAsStream = TasksThatCompute.class.getClassLoader().getResourceAsStream("it/units/sdm/" + title + ".txt")) {
            return new String(resourceAsStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    void main() throws Exception {

        String text = read("WarAndPeace");
        int cores = Runtime.getRuntime().availableProcessors();

        TermFrequencyBuilder termFrequencyBuilder = new TermFrequencyBuilder();


        for (var executor : List.of(
                Executors.newVirtualThreadPerTaskExecutor(),
                Executors.newFixedThreadPool(cores)
                )) {
            long start = System.currentTimeMillis();
            try (executor) {
                for (int i = 0; i < 200; i++) {
                    executor.submit(() -> termFrequencyBuilder.build(text));
                }
            }
            IO.println((System.currentTimeMillis() - start) + " ms");
        }
    }
}
