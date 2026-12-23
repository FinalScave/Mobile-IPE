package com.rapid.api.spelling.dictionary;

import java.util.Set;

public class DefaultDictionary implements Dictionary {
    protected Set<String> words;

    public DefaultDictionary(Set<String> words) {
        this.words = words;
    }

    @Override
    public String getName() {
        return "base";
    }

    @Override
    public boolean contains(String word) {
        return words.contains(word);
    }

    @Override
    public Set<String> getWords() {
        return words;
    }
}
