package com.rapid.framework.data.registry;

import android.util.ArrayMap;

import java.util.Map;

public class DefaultMapRegistry<K, V> implements MapRegistry<K, V> {
    protected final Map<K, V> map = new ArrayMap<>();

    @Override
    public synchronized void dispose() {
        map.clear();
    }

    @Override
    public synchronized void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public V get(K key) {
        return map.get(key);
    }
}
