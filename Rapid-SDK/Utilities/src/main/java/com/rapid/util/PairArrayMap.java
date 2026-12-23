package com.rapid.util;

import com.rapid.util.function.Predicate;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 使用 Pair 拼接的数组,低性能的 Map 结构,适用于数据量极小的场景
 * @param <K> 键类型
 * @param <V> 值类型
 */
public class PairArrayMap<K, V> implements Map<K, V>, Removable<Pair<K, V>> {
    protected final List<Pair<K, V>> pairs = new ArrayList<>();

    @Override
    public int size() {
        return pairs.size();
    }

    @Override
    public boolean isEmpty() {
        return pairs.isEmpty();
    }

    @Override
    public boolean containsKey(Object o) {
        return findPair(o) != null;
    }

    @Override
    public boolean containsValue(Object o) {
        for (Pair<K, V> pair : pairs) {
            if (Objects.equals(pair.value, o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public V get(Object o) {
        Pair<K, V> pair = findPair(o);
        if (pair != null) {
            return pair.value;
        }
        return null;
    }

    @Override
    public V put(K k, V v) {
        Pair<K, V> exists = findPair(k);
        if (exists == null) {
            exists = new Pair<>(k, v);
            pairs.add(exists);
        } else {
            exists.value = v;
        }
        return v;
    }

    @Override
    public V remove(Object o) {
        Pair<K, V> removed = removeFirstIf(pair -> Objects.equals(pair.key, o));
        if (removed != null) {
            return removed.value;
        }
        return null;
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> map) {
        for (Entry<? extends K, ? extends V> entry : map.entrySet()) {
            K key = entry.getKey();
            V value = entry.getValue();
            put(key, value);
        }
    }

    @Override
    public void clear() {
        pairs.clear();
    }

    @Override
    public Set<K> keySet() {
        LinearSet<K> set = new LinearSet<>();
        for (Pair<K, V> pair : pairs) {
            set.add(pair.key);
        }
        return set;
    }

    @Override
    public Collection<V> values() {
        LinearSet<V> set = new LinearSet<>();
        for (Pair<K, V> pair : pairs) {
            set.add(pair.value);
        }
        return set;
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        LinearSet<Entry<K, V>> set = new LinearSet<>();
        for (Pair<K, V> pair : pairs) {
            set.add(new AbstractMap.SimpleEntry<>(pair.key, pair.value));
        }
        return set;
    }

    @Override
    public Pair<K, V> removeFirstIf(Predicate<Pair<K, V>> predicate) {
        Iterator<Pair<K, V>> iterator = pairs.iterator();
        while (iterator.hasNext()) {
            Pair<K, V> next = iterator.next();
            if (predicate.test(next)) {
                iterator.remove();
                return next;
            }
        }
        return null;
    }

    @Override
    public List<Pair<K, V>> removeIf(Predicate<Pair<K, V>> predicate) {
        List<Pair<K, V>> result = new ArrayList<>();
        Iterator<Pair<K, V>> iterator = pairs.iterator();
        while (iterator.hasNext()) {
            Pair<K, V> next = iterator.next();
            if (predicate.test(next)) {
                iterator.remove();
                result.add(next);
            }
        }
        return result;
    }

    private Pair<K, V> findPair(Object key) {
        for (Pair<K, V> pair : pairs) {
            if (Objects.equals(pair.key, key)) {
                return pair;
            }
        }
        return null;
    }
}
