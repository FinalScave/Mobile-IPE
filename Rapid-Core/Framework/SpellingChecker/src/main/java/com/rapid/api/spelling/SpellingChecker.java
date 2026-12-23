package com.rapid.api.spelling;

import com.rapid.api.spelling.dictionary.Dictionary;

import java.util.List;

/**
 * 拼写检查引擎
 */
public interface SpellingChecker {

    /**
     * 添加字典
     * @param dictionary 字典
     */
    void addDictionary(Dictionary dictionary);

    /**
     * 移除指定名称的字典
     * @param name 字典名称
     */
    void removeDictionary(String name);

    /**
     * 字典是否加载完毕
     * @param name 字典
     */
    boolean isDictionaryLoad(String name);

    /**
     * 单词是否正确
     * @param word 单词
     */
    boolean isCorrect(String word);

    /**
     * 获取建议
     * @param word 单词
     * @param limit 限制
     * @param quality 质量等级
     */
    List<String> getSuggestions(String word, int limit, int quality);

    /**
     * 获取可能的单词
     * @param prefix 前缀
     */
    List<String> getVariants(String prefix);

    /**
     * 重置
     */
    void reset();
}
