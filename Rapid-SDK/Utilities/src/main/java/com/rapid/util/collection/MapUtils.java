package com.rapid.util.collection;

import com.rapid.util.Pair;
import com.rapid.util.function.Predicate2;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Map工具类
 */
public final class MapUtils {
    /**
     * 根据条件移除Map中内容
     */
    public static <K, V> void removeAll(Map<K, V> map, Predicate2<K, V> predicate) {
        Iterator<Map.Entry<K, V>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<K, V> entry = iterator.next();
            if (predicate.test(entry.getKey(), entry.getValue())) {
                iterator.remove();
            }
        }
    }

    /**
     * 根据Pair生成Map
     */
    @SafeVarargs
    public static <K, V> Map<K, V> mapOf(Pair<K, V>... pairs) {
        Map<K, V> map = new HashMap<>();
        for (Pair<K, V> pair : pairs) {
            map.put(pair.getKey(), pair.getValue());
        }
        return map;
    }

    /**
     * 根据Pair生成Map
     */
    public static <K, V> Map<K, V> mapOf(Iterable<Pair<K, V>> pairs) {
        Map<K, V> map = new HashMap<>();
        for (Pair<K, V> pair : pairs) {
            map.put(pair.getKey(), pair.getValue());
        }
        return map;
    }

    /**
     * 获取两个Map拼接的结果（不改变原Map）
     */
    public static <K, V> Map<K, V> combineMaps(Map<K, V> map1, Map<K, V> map2) {
        if (map1 == null && map2 == null) {
            return null;
        }
        if (map1 != null && map2 == null) {
            return map1;
        }
        if (map1 == null && map2 != null) {
            return map2;
        }
        Map<K, V> result = new HashMap<>();
        result.putAll(map1);
        result.putAll(map2);
        return result;
    }
}
