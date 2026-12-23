package com.rapid.api.spelling.dictionary;

import java.util.Set;

/**
 * 字典
 */
public interface Dictionary {
    String getName();

    boolean contains(String word);

    Set<String> getWords();
}
