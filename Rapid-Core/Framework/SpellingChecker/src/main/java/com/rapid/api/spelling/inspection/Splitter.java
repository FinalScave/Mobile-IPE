package com.rapid.api.spelling.inspection;

/**
 * 单词分割器
 */
public interface Splitter {
    /**
     * 分割文本
     */
    Iterable<String> split(String text);
}
