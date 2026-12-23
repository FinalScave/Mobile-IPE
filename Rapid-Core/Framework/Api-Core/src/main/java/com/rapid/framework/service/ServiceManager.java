package com.rapid.framework.service;

import com.rapid.framework.Disposable;
import com.rapid.framework.data.Key;
import com.rapid.util.function.Consumer;
import com.rapid.util.function.Predicate;

/**
 * 服务管理器
 */
public interface ServiceManager extends Disposable {
    /**
     * 注册Service
     * @param key 键名
     * @param service Service
     */
    <T extends Service> void registerService(Key<T> key, T service);

    /**
     * 判断是否存在指定类型的服务
     * @param key Service的键名
     */
    <T extends Service> boolean hasService(Key<T> key);

    /**
     * 获取Service
     * @param key 键名
     */
    <T extends Service> T getService(Key<T> key);

    /**
     * 获取Service
     * @param key 键名
     * @param consumer 回调
     */
    <T extends Service> void withService(Key<T> key, Consumer<T> consumer);

    /**
     * 遍历所有Service
     */
    void forEachService(Consumer<Service> consumer);
}
