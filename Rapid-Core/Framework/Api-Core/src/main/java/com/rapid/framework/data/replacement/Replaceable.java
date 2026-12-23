package com.rapid.framework.data.replacement;

/**
 * 可替换的数据
 */
public interface Replaceable<T> {
    /**
     * 增加替换内容
     */
    Replaceable<T> addReplaceContent(String target, String replacement);

    /**
     * 增加替换内容
     * @param replaceContent 替换内容
     */
    Replaceable<T> addReplaceContent(ReplaceContent replaceContent);

    /**
     * 执行替换操作
     * @return 替换后的内容对象
     */
    T replace();
}
