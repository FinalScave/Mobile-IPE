package com.rapid.api.lang.engine.completion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The class for storing completion items
 * @author Scave
 */
public class CompletionResult {
    public boolean isIncomplete;
    private List<CompletionItem> items;

    public CompletionResult() {
        this.items = new ArrayList<>();
    }

    public CompletionResult(boolean isIncomplete, List<CompletionItem> items) {
        this.isIncomplete = isIncomplete;
        this.items = items;
    }

    public CompletionItem get(int index) {
        return items.get(index);
    }

    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    public void add(CompletionItem item) {
        items.add(item);
    }

    public void addAll(List<CompletionItem> items) {
        this.items.addAll(items);
    }

    public void addAll(CompletionResult result) {
        this.items.addAll(result.items);
    }

    public void setItems(List<CompletionItem> items) {
        this.items = items;
    }

    public List<CompletionItem> getItems() {
        return items;
    }

    public void sort(Comparator<CompletionItem> comparator) {
        Collections.sort(items, comparator);
    }

    public void copyTo(CompletionResult result) {
        result.isIncomplete = isIncomplete;
        result.items = items;
    }
}
