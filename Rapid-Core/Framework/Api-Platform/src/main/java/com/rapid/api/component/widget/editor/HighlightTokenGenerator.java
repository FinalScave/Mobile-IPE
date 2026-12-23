package com.rapid.api.component.widget.editor;

public final class HighlightTokenGenerator {
    public static int order = 100;

    public static int generate() {
        return order++;
    }
}
