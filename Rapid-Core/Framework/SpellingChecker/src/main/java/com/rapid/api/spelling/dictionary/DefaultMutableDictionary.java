package com.rapid.api.spelling.dictionary;

import java.util.Set;

public class DefaultMutableDictionary extends DefaultDictionary implements MutableDictionary {

    public DefaultMutableDictionary(Set<String> words) {
        super(words);
    }

    @Override
    public void addWord(String word) {
        words.add(word);
    }

    @Override
    public void removeWord(String word) {
        words.remove(word);
    }

    @Override
    public void clear() {
        words.clear();
    }
}
