package it.units.sdm.termfrequency;

import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

public class TermFrequency {

    private final Map<String, Integer> map;

    public TermFrequency(Map<String, Integer> map) {
        this.map = new TreeMap<>(map);
    }

    public Map<String, Integer> map() {
        return Collections.unmodifiableMap(map);
    }

    public Map<String, Integer> byFrequency() {
        Comparator<String> c = (o1, o2) -> {
            int f1 = map.get(o1);
            int f2 = map.get(o2);
            return f2 == f1 ? o1.compareTo(o2) : f2 - f1;
        };
        Map<String, Integer> sortedMap = new TreeMap<>(c);
        sortedMap.putAll(map);
        return sortedMap;
    }
}
