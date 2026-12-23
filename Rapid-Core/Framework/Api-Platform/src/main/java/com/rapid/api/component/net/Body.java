package com.rapid.api.component.net;

import com.rapid.util.Pair;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public interface Body {
    byte[] getBytes();

    String asString();

    Iterable<Pair<String, String>> asPairs();

    class Builder {
        private List<Pair<String, String>> pairs = new ArrayList<>();

        public Builder add(String key, Object value) {
            Class<?> valueClass = value.getClass();
            if (!valueClass.isPrimitive() || valueClass != String.class) {
                throw new IllegalArgumentException("value must be primitive or string");
            }
            pairs.add(new Pair<>(key, String.valueOf(value)));
            return this;
        }

        public Builder set(JSONObject json) {
            Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                try {
                    add(key, json.get(key));
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            return this;
        }

        public Body build() {
            return new InternalBody(this);
        }

        private static class InternalBody implements Body {
            private Builder builder;

            public InternalBody(Builder builder) {
                this.builder = builder;
            }

            @Override
            public byte[] getBytes() {
                return asString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String asString() {
                JSONObject root = new JSONObject();
                for (Pair<String, String> pair : builder.pairs) {
                    try {
                        root.putOpt(pair.key, pair.value);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
                return root.toString();
            }

            @Override
            public Iterable<Pair<String, String>> asPairs() {
                return builder.pairs;
            }
        }
    }
}