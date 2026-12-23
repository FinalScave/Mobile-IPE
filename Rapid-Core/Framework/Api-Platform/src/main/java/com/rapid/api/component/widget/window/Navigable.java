package com.rapid.api.component.widget.window;

/**
 * 支持导航的视图接口
 * @author Scave
 */
public interface Navigable {
    /**
     * 开始导航模式
     */
    void startNavigation();

    /**
     * 关闭导航模式
     */
    void finishNavigation();

    /**
     * 是否为导航模式
     */
    boolean isNavigationMode();
}
