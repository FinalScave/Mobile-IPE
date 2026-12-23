package com.rapid.api.spelling.dictionary;

/**
 * 支持修改的字典
 */
public interface MutableDictionary extends Dictionary {
    /**
     * 添加单词
     * @param word 单词
     */
    void addWord(String word);

    /**
     * 移除单词
     * @param word 单词
     */
    void removeWord(String word);

    /**
     * 清除
     */
    void clear();
}
