package com.rapid.api.framework.domain;

import com.rapid.framework.data.Key;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.component.widget.window.Window;

/**
 * 工程实操功能相关数据键名定义
 */
public interface DomainDataKeys {
    /**
     * 多窗口视图容器
     */
    Key<Windows> WINDOWS = new Key<>(Windows.class);

    /**
     * 当前编辑器
     */
    Key<Window> WINDOW = new Key<>(Window.class);
}
