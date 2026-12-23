package com.rapid.api.component.page.plugin;

import android.content.Intent;

import com.rapid.api.component.page.ActivityResultCallback;

/**
 * 快捷插件窗口操作
 */
public interface PluginPageOperator {
    /**
     * 跳转至插件窗口
     *
     * @param pageClass 插件窗口类名
     */
    void startPluginPage(Class<? extends PluginPage> pageClass);

    /**
     * 跳转至插件窗口
     *
     * @param pageClass 插件窗口类名
     * @param intent    欲传递的参数信息
     */
    void startPluginPage(Class<? extends PluginPage> pageClass, Intent intent);

    /**
     * 跳转至插件窗口并要求返回结果
     *
     * @param pageClass   PluginWindow
     * @param requestCode 请求码
     * @param callback    回调
     */
    void startPluginPageForResult(Class<? extends PluginPage> pageClass, int requestCode, ActivityResultCallback callback);

    /**
     * 跳转至插件窗口并要求返回结果
     *
     * @param pageClass   PluginWindow
     * @param requestCode 请求码
     * @param intent      欲传递的参数信息
     * @param callback    回调
     */
    void startPluginPageForResult(Class<? extends PluginPage> pageClass, int requestCode, Intent intent, ActivityResultCallback callback);
}
