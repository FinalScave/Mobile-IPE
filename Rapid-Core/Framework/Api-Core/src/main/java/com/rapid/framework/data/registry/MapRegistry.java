package com.rapid.framework.data.registry;

/**
 * 基于K-V的注册表
 */
public interface MapRegistry<K, V> extends Registry {
    /**
     * 置入数据
     * @param key 键名
     * @param value 数据
     */
    void put(K key, V value);

    /**
     * 获取数据
     * @param key 键名
     */
    V get(K key);
}
