package studio.java.base.lang.java.util;

import studio.java.base.lang.java.compiler.file.JavaFileStore;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Cache maps a file + an arbitrary key to a value. When the file is modified, the mapping expires. */
public class Cache<K, V> {
    private static class Key<K> {
        final File file;
        final K key;

        Key(File file, K key) {
            this.file = file;
            this.key = key;
        }

        @Override
        public boolean equals(Object other) {
            if (other.getClass() != Key.class) return false;
            Key<?> that = (Key<?>) other;
            return Objects.equals(this.key, that.key) && Objects.equals(this.file, that.file);
        }

        @Override
        public int hashCode() {
            return Objects.hash(file, key);
        }
    }

    private class Value {
        final V value;
        final long created = System.currentTimeMillis();

        Value(V value) {
            this.value = value;
        }
    }

    private final Map<Key<?>, Value> map = new HashMap<>();

    public boolean has(File file, K k) {
        return !needs(file, k);
    }

    public boolean needs(File file, K k) {
        // If key is not in map, it needs to be loaded
        Key<K> key = new Key<>(file, k);
        if (!map.containsKey(key)) return true;

        // If key was loaded before file was last modified, it needs to be reloaded
        Value value = map.get(key);
        long modified = JavaFileStore.modified(file);
        // TODO remove all keys associated with file when file changes
        return value.created < modified;
    }

    public void load(File file, K k, V v) {
        // TODO limit total size of cache
        Key<K> key = new Key<K>(file, k);
        Value value = new Value(v);
        map.put(key, value);
    }

    public V get(File file, K k) {
        Key<K> key = new Key<>(file, k);
        if (!map.containsKey(key)) {
            throw new IllegalArgumentException(k + " is not in map " + map);
        }
        return map.get(key).value;
    }
}
