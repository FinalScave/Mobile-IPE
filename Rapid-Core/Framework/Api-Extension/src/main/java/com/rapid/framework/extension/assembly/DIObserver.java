package com.rapid.framework.extension.assembly;

import com.rapid.framework.data.Key;

/**
 * 依赖注入时，监听依赖重注入的接口
 */
public interface DIObserver {
    /**
     * 当依赖注入再次发生时会调用该方法
     * @param key 数据在系统中定义的键名
     * @param value 本次依赖注入发生时注入的值
     */
    void onDIHappened(Key<?> key, Object value);
}
