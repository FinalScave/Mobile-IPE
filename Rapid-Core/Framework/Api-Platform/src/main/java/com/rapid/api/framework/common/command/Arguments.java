package com.rapid.api.framework.common.command;

import androidx.collection.ArrayMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.rapid.util.Pair;

import java.util.Map;

public class Arguments {
    public final static Arguments NULL = new Arguments();
    private final static String KEY_FIRST_ARG = "@0";
    private final Map<String, Object> map;

    public Arguments() {
        map = new ArrayMap<>();
    }

    public Arguments(Map<String, Object> map) {
        this.map = map;
    }

    public Object get(String key) {
        return map.get(key);
    }

    public Object getOrDefault(String key, Object defValue) {
        Object o = map.get(key);
        if (o == null) {
            o = defValue;
        }
        return o;
    }

    @SuppressWarnings("unchecked")
    public <T> T getAndCast(String key) {
        return (T) map.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T getOrDefaultAndCast(String key, T defValue) {
        Object o = map.get(key);
        if (o == null) {
            o = defValue;
        }
        return (T) o;
    }

    @SuppressWarnings("unchecked")
    public <T> T getSingle() {
        Object o = map.get(KEY_FIRST_ARG);
        if (o == null && !map.isEmpty()) {
            o = map.values().iterator().next();
        }
        return (T) o;
    }

    public void set(String key, Object value) {
        map.put(key, value);
    }

    public boolean has(String key) {
        return map.containsKey(key);
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    public static Arguments single(Object value) {
        Arguments arguments = new Arguments();
        arguments.set(KEY_FIRST_ARG, arguments);
        return arguments;
    }

    public static Arguments single(String key, Object value) {
        Arguments arguments = new Arguments();
        arguments.set(key, value);
        return arguments;
    }

    public static Arguments single(Pair<String, Object> pair) {
        Arguments arguments = new Arguments();
        arguments.set(pair.key, pair.value);
        return arguments;
    }

    @SafeVarargs
    public static Arguments fromPairs(Pair<String, Object>... pairs) {
        Arguments arguments = new Arguments();
        for (Pair<String, Object> pair : pairs) {
            arguments.set(pair.key, pair.value);
        }
        return arguments;
    }

    public static Arguments fromJson(String jsonText) {
        Arguments arguments = new Arguments();
        JsonObject root = JsonParser.parseString(jsonText).getAsJsonObject();
        for (String key : root.keySet()) {
            JsonElement element = root.get(key);
            if (element.isJsonPrimitive()) {
                JsonPrimitive primitive = (JsonPrimitive) element;
                if (primitive.isString()) {
                    arguments.set(key, primitive.getAsString());
                } else if (primitive.isBoolean()) {
                    arguments.set(key, primitive.getAsBoolean());
                } else if (primitive.isNumber()) {
                    Number number = primitive.getAsNumber();
                    arguments.set(key, number);
                }
            } else if (element.isJsonNull()) {
                arguments.set(key, null);
            }
        }
        return arguments;
    }
}
