package com.rapid.api.spelling.loader;

import com.rapid.api.spelling.dictionary.Dictionary;
import com.rapid.api.spelling.dictionary.DefaultDictionary;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public class ResourcesLoader implements Loader2<ClassLoader, String> {

    public Dictionary load(Class<?> clazz, String source) {
        return load(clazz.getClassLoader(), source);
    }

    @Override
    public Dictionary load(ClassLoader classLoader, String source) {
        try {
            Set<String> words = new HashSet<>();
            InputStream stream = classLoader.getResourceAsStream(source);
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream));
            String line;
            while ((line = reader.readLine()) != null) {
                String trim = line.trim();
                words.add(trim);
            }
            stream.close();
            return new DefaultDictionary(words);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
