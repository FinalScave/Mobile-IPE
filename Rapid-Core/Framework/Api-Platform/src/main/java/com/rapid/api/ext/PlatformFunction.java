package com.rapid.api.ext;

import com.rapid.api.Unit;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.SharedPreferences;
import com.rapid.framework.data.SystemPath;
import com.rapid.framework.service.Service;

/**
 * Rapid框架快捷函数
 */
public interface PlatformFunction {
    default SystemPath getSystemPath() {
        return getFramework().getSystemPath();
    }

    default SharedPreferences getSharedPreferences() {
        return getFramework().getSharedPreferences();
    }

    default ProjectFramework getProjectFramework() {
        return getFramework().getFramework(Unit.Keys.PROJECT);
    }

    default AppThemeService getAppThemeService() {
        return getService(CommonServiceKeys.APP_THEME);
    }

    default EditorThemeService getEditorThemeService() {
        return getService(DomainServiceKeys.EDITOR_THEME);
    }

    default Rapid getFramework() {
        return Rapid.getInstance();
    }

    default <T extends Service> T getService(Key<T> key) {
        return Rapid.getInstance().getService(key);
    }

    default <T> void putData(Key<T> key, T data) {
        Rapid.getInstance().putData(key, data);
    }

    default <T> void putWeakData(Key<T> key, T data) {
        Rapid.getInstance().putWeakData(key, data);
    }

    default <T> T getData(Key<T> key) {
        return Rapid.getInstance().getData(key);
    }
}
