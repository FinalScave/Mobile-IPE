package com.rapid.api.ext.spelling;

import android.content.Context;

import com.rapid.api.spelling.dictionary.Dictionary;
import com.rapid.api.spelling.dictionary.DefaultDictionary;
import com.rapid.api.spelling.loader.Loader2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public class AssetsLoader implements Loader2<Context, String> {
    @Override
    public Dictionary load(Context context, String source) {
        try {
            InputStream stream = context.getAssets().open(source);
            Set<String> words = new HashSet<>();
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
