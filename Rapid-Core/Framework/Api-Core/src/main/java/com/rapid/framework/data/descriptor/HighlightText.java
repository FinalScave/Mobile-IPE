package com.rapid.framework.data.descriptor;

/**
 * 高亮文本结构体
 */
public class HighlightText {
    public final String string;
    public final IntRange[] ranges;

    public HighlightText(String string) {
        this(string, null);
    }

    public HighlightText(String string, IntRange[] ranges) {
        this.string = string;
        this.ranges = ranges;
    }
}
