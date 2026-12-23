package com.rapid.api.ext.framework;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.rapid.api.Unit;
import com.rapid.api.component.QuickOperator;
import com.rapid.api.component.page.plugin.PluginPage;
import com.rapid.api.component.page.ActivityResultCallback;
import com.rapid.api.component.page.plugin.PluginPageOperator;
import com.rapid.api.component.widget.selector.FileSelector;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.api.framework.program.ProgramServiceKeys;
import com.rapid.api.framework.project.ProjectDataKeys;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.logging.Logger;
import com.rapid.api.project.Project;
import com.rapid.framework.ContextFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.SystemPath;
import com.rapid.framework.document.Categories;
import com.rapid.framework.document.annotation.ClassDescription;
import com.rapid.framework.document.annotation.ClassFunctionDescription;
import com.rapid.framework.service.Service;

/**
 * 工具基础类
 *
 * @author Scave
 */
@ClassDescription(
        category = Categories.FRAMEWORK,
        bundle = "com.rapid.api.desc-project",
        key = "BaseObject"
)
public abstract class BaseObject implements QuickOperator, PluginPageOperator {

    @ClassFunctionDescription(key = "BaseObject.getFramework")
    public final ContextFramework getFramework() {
        return Rapid.getInstance();
    }

    public final <T extends Service> T getService(Key<T> key) {
        return getFramework().getService(key);
    }

    public final <T> T getData(Key<T> key) {
        return getFramework().getData(key);
    }

    public final Activity getActivity() {
        return Rapid.getInstance().getData(CommonDataKeys.ACTIVITY);
    }

    public final AppCompatActivity getAppCompatActivity() {
        return (AppCompatActivity) Rapid.getInstance().getData(CommonDataKeys.ACTIVITY);
    }

    public final Context getApplicationContext() {
        return Rapid.getInstance().getData(CommonDataKeys.APPLICATION_CONTEXT);
    }

    public final SharedPreferences getSharedPreferences() {
        return Rapid.getInstance().getSharedPreferences();
    }

    public final SystemPath getSystemPath() {
        return Rapid.getInstance().getSystemPath();
    }

    public final AppThemeService getAppThemeService() {
        return getService(CommonServiceKeys.APP_THEME);
    }

    public final EditorThemeService getEditorThemeService() {
        return getService(DomainServiceKeys.EDITOR_THEME);
    }

    public final IconService getIconService() {
        return getService(CommonServiceKeys.ICON);
    }

    public final Logger getPlatformLogger() {
        return getData(CommonDataKeys.LOGGER);
    }

    public final ProjectFramework getProjectFramework() {
        return getFramework().getFramework(Unit.Keys.PROJECT);
    }

    public Project getProject() {
        return Rapid.getInstance().getData(ProjectDataKeys.PROJECT);
    }

    public final void runUI(Runnable runnable) {
        getActivity().runOnUiThread(runnable);
    }

    @Override
    public final void openConsole(String command) {
        getService(CommonServiceKeys.QUICK_PAGE).openConsole(command);
    }

    @Override
    public final void openFileSelector(String[] suffixes, FileSelector.FileCallback callback) {
        getService(CommonServiceKeys.QUICK_PAGE).openFileSelector(suffixes, callback);
    }

    @Override
    public final void openFileSelector(String[] suffixes, int mode, FileSelector.FileCallback callback) {
        getService(CommonServiceKeys.QUICK_PAGE).openFileSelector(suffixes, mode, callback);
    }

    @Override
    public final void openBrowser(String url) {
        getService(CommonServiceKeys.QUICK_PAGE).openBrowser(url);
    }

    @Override
    public final void startActivityForResult(Intent intent, int requestCode, ActivityResultCallback callback) {
        getService(CommonServiceKeys.QUICK_PAGE).startActivityForResult(intent, requestCode, callback);
    }

    @Override
    public final void openSettingsPage(String id) {
        getService(CommonServiceKeys.QUICK_PAGE).openSettingsPage(id);
    }

    @Override
    public void startPluginPage(Class<? extends PluginPage> pageClass) {
        getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPage(pageClass);
    }

    @Override
    public void startPluginPage(Class<? extends PluginPage> pageClass, Intent intent) {
        getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPage(pageClass, intent);
    }

    @Override
    public void startPluginPageForResult(Class<? extends PluginPage> pageClass, int requestCode, ActivityResultCallback callback) {
        getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPageForResult(pageClass, requestCode, callback);
    }

    @Override
    public void startPluginPageForResult(Class<? extends PluginPage> pageClass, int requestCode, Intent intent, ActivityResultCallback callback) {
        getService(ProgramServiceKeys.PLUGIN_PAGE).startPluginPageForResult(pageClass, requestCode, intent, callback);
    }
}
