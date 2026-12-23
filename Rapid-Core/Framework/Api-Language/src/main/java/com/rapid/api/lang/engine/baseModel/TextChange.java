package com.rapid.api.lang.engine.baseModel;


import com.rapid.framework.data.document.Range;

/**
 * 文本变更详情
 * @author Scave
 */
public class TextChange {

    /**
     * 位置区间
     */
    public Range range;

    /**
     * length
     */
    public Integer rangeLength;

    /**
     * 变更的文本
     */
    public String text;
}
