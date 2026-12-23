package com.rapid.api.spelling.inspection;

import java.util.ArrayList;
import java.util.List;

public class IdentifierSplitter implements Splitter {
    @Override
    public Iterable<String> split(String text) {
        List<String> result = new ArrayList<>();
        String word = null;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isUpperCase(ch)) {
                if (word != null) {
                    result.add(word);
                }
                word = String.valueOf(ch);
            } else if (ch == '_' || Character.isDigit(ch)) {
                if (word != null) {
                    result.add(word);
                }
                word = null;
            } else {
                if (word == null) {
                    word = String.valueOf(ch);
                } else {
                    word = word + ch;
                }
            }
        }
        if (word != null) {
            result.add(word);
        }
        return result;
    }
}
