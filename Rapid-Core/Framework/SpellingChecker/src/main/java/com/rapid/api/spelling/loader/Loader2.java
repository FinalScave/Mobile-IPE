package com.rapid.api.spelling.loader;

import com.rapid.api.spelling.dictionary.Dictionary;

/**
 * 字典加载器
 */
public interface Loader2<T, S> {
    /**
     * 加载字典
     * @param source 来源
     */
    Dictionary load(T env, S source);
}
