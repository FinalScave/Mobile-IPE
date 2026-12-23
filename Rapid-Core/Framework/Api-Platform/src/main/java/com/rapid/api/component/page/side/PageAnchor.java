package com.rapid.api.component.page.side;

/**
 * 功能页Anchor
 */
public enum PageAnchor {
    LEFT("left"),
    RIGHT("right"),
    BOTTOM("bottom"), // 底部-半屏显示
    BOTTOM_EXPANDED("bottom-full"); // 底部-全屏显示

    public final String name;

    PageAnchor(String name) {
        this.name = name;
    }
}
