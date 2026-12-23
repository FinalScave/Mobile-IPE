package com.rapid.api.spelling.loader;

import com.rapid.api.spelling.dictionary.Dictionary;
import com.rapid.api.spelling.dictionary.DefaultDictionary;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public class InputStreamLoader implements Loader<InputStream> {
    @Override
    public Dictionary load(InputStream source) {
        try {
            Set<String> words = new HashSet<>();
            BufferedReader reader = new BufferedReader(new InputStreamReader(source));
            String line;
            while ((line = reader.readLine()) != null) {
                String trim = line.trim();
                words.add(trim);
            }
            source.close();
            return new DefaultDictionary(words);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
