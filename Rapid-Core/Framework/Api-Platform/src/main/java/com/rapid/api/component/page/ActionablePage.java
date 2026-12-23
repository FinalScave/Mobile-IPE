package com.rapid.api.component.page;

import android.content.Intent;

import com.rapid.api.Platform;
import com.rapid.api.component.Actionable;
import com.rapid.api.component.QuickOperator;
import com.rapid.api.component.page.plugin.PluginPage;
import com.rapid.api.component.page.plugin.PluginPageOperator;
import com.rapid.api.component.widget.selector.FileSelector;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.program.ProgramServiceKeys;

/**
 * 可操作的页面接口
 *
 * @author Scave
 */
public interface ActionablePage extends Actionable, PluginPageOperator, QuickOperator {
    @Override
    default void openConsole(String command) {
        Platform.getService(CommonServiceKeys.QUICK_PAGE).openConsole(command);
    }

    @Override
    default void openFileSelector(String[] suffixes, FileSelector.FileCallback callback) {
        Platform.getService(CommonServiceKeys.QUICK_PAGE).openFileSelector(suffixes, callback);
    }

    @Override
    default void openFileSelector(String[] suffixes, int mode, FileSelector.FileCallback callback) {
        Platform.getService(CommonServiceKeys.QUICK_PAGE).openFileSelector(suffixes, mode, callback);
    }

    @Override
    default void openBrowser(String url) {
        Platform.getService(CommonServiceKeys.QUICK_PAGE).openBrowser(url);
    }

    @Override
    default void startActivityForResult(Intent intent, int requestCode, ActivityResultCallback callback) {
        Platform.getService(CommonServiceKeys.QUICK_PAGE).startActivityForResult(intent, requestCode, callback);
    }

    @Override
    default void openSettingsPage(String id) {
        Platform.getService(CommonServiceKeys.QUICK_PAGE).openSettingsPage(id);
    }

    @Override
    default void startPluginPage(Class<? extends PluginPage> pageClass) {
        Platform.getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPage(pageClass);
    }

    @Override
    default void startPluginPage(Class<? extends PluginPage> pageClass, Intent intent) {
        Platform.getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPage(pageClass, intent);
    }

    @Override
    default void startPluginPageForResult(Class<? extends PluginPage> pageClass, int requestCode, ActivityResultCallback callback) {
        Platform.getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPageForResult(pageClass, requestCode, callback);
    }

    @Override
    default void startPluginPageForResult(Class<? extends PluginPage> pageClass, int requestCode, Intent intent, ActivityResultCallback callback) {
        Platform.getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPageForResult(pageClass, requestCode, intent, callback);
    }
}
