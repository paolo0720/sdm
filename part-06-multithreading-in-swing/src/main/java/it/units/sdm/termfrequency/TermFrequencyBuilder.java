package it.units.sdm.termfrequency;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class TermFrequencyBuilder {

    private final Set<String> stopWords = Set.of("a", "the", "an", "of", "by", "as", "in", "and", "to", "for", "is", "that", "with", "be", "are", "it", "this", "on", "at", "but", "not", "from", "");

    private Tokenizer tokenizer = text -> Arrays.asList(text.split("[^A-Za-z]+"));
    private Normalizer normalizer = String::toLowerCase;
    private Filter filter = token -> !stopWords.contains(token);

    public void setTokenizer(Tokenizer tokenizer) {
        this.tokenizer = tokenizer;
    }

    public void setNormalizer(Normalizer normalizer) {
        this.normalizer = normalizer;
    }

    public void setFilter(Filter filter) {
        this.filter = filter;
    }

    private String getText(URL url) throws IOException {
        try (InputStream inputStream = url.openStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public TermFrequency build(URL url) throws IOException {
        String text = getText(url);
        return build(text);
    }

    public TermFrequency build(String text) {
        Collection<String> tokens = tokenizer.tokenize(text);
        Map<String, Integer> map = new HashMap<>();
        for (String term : tokens) {
            term = normalizer.normalize(term);
            if (filter.accept(term)) {
                map.merge(term, 1, (v, d) -> v + 1);
            }
        }
        return new TermFrequency(map);
    }

    public static Map<String, Integer> getByFrequency(String title) throws URISyntaxException, IOException {
        URL url = new URI("http://127.0.0.1:8080/" + title).toURL();
        TermFrequencyBuilder termFrequencyBuilder = new TermFrequencyBuilder();
        TermFrequency termFrequency = termFrequencyBuilder.build(url);
        return termFrequency.byFrequency();
    }

    public static Map<String, Integer> countTerms(String title) throws URISyntaxException, IOException {
        System.out.println("Starting: " + title);
        long startTime = System.currentTimeMillis();
        URL url = new URI("http://127.0.0.1:8080/" + title).toURL();
        TermFrequencyBuilder termFrequencyBuilder = new TermFrequencyBuilder();
        TermFrequency termFrequency = termFrequencyBuilder.build(url);
        long endTime = System.currentTimeMillis();
        System.out.println("Finished: " + title + " time: " + (endTime - startTime) + " ms");
        return termFrequency.map();
    }

}
