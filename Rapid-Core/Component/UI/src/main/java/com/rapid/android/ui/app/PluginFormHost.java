package com.rapid.android.ui.app;

import android.view.View;

/**
 * 插件窗口宿主接口
 */
public interface PluginFormHost {
    /**
     * 初始化界面
     * @param view 布局
     * @param title 标题
     */
    void initialize(View view, String title);

    /**
     * 初始化界面
     * @param view 布局
     * @param title 标题
     */
    void initialize(View view, String title, View.OnClickListener backListener);

    /**
     * 设置标题
     * @param title 标题文本
     */
    void setTitle(String title);
}
