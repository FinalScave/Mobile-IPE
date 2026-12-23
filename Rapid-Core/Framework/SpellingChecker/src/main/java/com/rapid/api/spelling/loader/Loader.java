package com.rapid.api.spelling.loader;

import com.rapid.api.spelling.dictionary.Dictionary;

/**
 * 字典加载器
 */
public interface Loader<S> {
    /**
     * 加载字典
     * @param source 来源
     */
    Dictionary load(S source);
}
