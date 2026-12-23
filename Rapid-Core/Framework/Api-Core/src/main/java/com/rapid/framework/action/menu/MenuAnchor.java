package com.rapid.framework.action.menu;

/**
 * 菜单Anchor
 */
public enum MenuAnchor {
    FRONT("front"),
    END("end");

    public final String name;

    MenuAnchor(String name) {
        this.name = name;
    }
}
