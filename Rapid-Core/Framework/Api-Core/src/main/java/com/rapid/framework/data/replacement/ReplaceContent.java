package com.rapid.framework.data.replacement;

/**
 * 替换内容
 */
public interface ReplaceContent {
    /**
     * 获取欲替换的目标内容
     */
    String getTarget();

    /**
     * 获取替换的内容
     */
    String getReplacement();
}
