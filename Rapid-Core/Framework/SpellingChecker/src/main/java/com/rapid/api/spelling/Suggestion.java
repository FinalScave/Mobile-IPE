package com.rapid.api.spelling;

public class Suggestion implements Comparable<Suggestion> {
    private final String word;
    private final int metrics;

    public Suggestion(String word, int metrics) {
        this.word = word;
        this.metrics = metrics;
    }

    public String getWord() {
        return word;
    }

    public int getMetrics() {
        return metrics;
    }

    public int compareTo(Suggestion o) {
        int c = Integer.compare(getMetrics(), o.getMetrics());
        return c != 0 ? c : word.compareTo(o.word);
    }
}