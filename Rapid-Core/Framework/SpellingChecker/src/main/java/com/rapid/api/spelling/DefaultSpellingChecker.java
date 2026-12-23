package com.rapid.api.spelling;

import com.rapid.api.spelling.dictionary.Dictionary;
import com.rapid.api.spelling.inspection.IdentifierSplitter;
import com.rapid.api.spelling.inspection.Splitter;
import com.rapid.util.collection.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 基础拼写检查引擎
 */
public class DefaultSpellingChecker implements SpellingChecker {
    private List<Dictionary> dictionaries = new ArrayList<>();
    private Splitter splitter = new IdentifierSplitter();

    @Override
    public void addDictionary(Dictionary dictionary) {
        dictionaries.add(dictionary);
    }

    @Override
    public void removeDictionary(String name) {
        CollectionUtils.removeFirst(dictionaries, dictionary -> {
            return dictionary.getName().equals(name);
        });
    }

    @Override
    public boolean isDictionaryLoad(String name) {
        return CollectionUtils.hasAny(dictionaries, dictionary -> {
            return dictionary.getName().equals(name);
        });
    }

    @Override
    public boolean isCorrect(String word) {
        boolean state = false;
        Iterable<String> strings = splitter.split(word);
        for (Dictionary dictionary : dictionaries) {
            for (String string : strings) {
                if (dictionary.contains(string.toLowerCase())) {
                    state = true;
                }
            }
        }
        return state;
    }

    @Override
    public List<String> getSuggestions(String word, int limit, int quality) {
        List<String> result = new ArrayList<>();
        for (Dictionary dictionary : dictionaries) {
            for (String dicWord : dictionary.getWords()) {
                if (dicWord.compareTo(word) < 2) {
                    result.add(dicWord);
                }
            }
        }
        return result;
    }

    @Override
    public List<String> getVariants(String prefix) {
        List<String> result = new ArrayList<>();
        for (Dictionary dictionary : dictionaries) {
            for (String word : dictionary.getWords()) {
                if (word.startsWith(prefix)) {
                    result.add(word);
                }
            }
        }
        return result;
    }

    @Override
    public void reset() {
        dictionaries.clear();
    }
}
