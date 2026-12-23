package com.rapid.api.spelling.loader;

import com.rapid.api.spelling.dictionary.DefaultDictionary;
import com.rapid.api.spelling.dictionary.Dictionary;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public class FilerLoader implements Loader<File> {
    @Override
    public Dictionary load(File source) {
        try {
            Set<String> words = new HashSet<>();
            FileInputStream stream = new FileInputStream(source);
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
            String line;
            while ((line = reader.readLine()) != null) {
                String trim = line.trim();
                words.add(trim);
            }
            reader.close();
            return new DefaultDictionary(words);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
