package com.rapid.api.framework.domain;

import com.rapid.api.framework.domain.editor.CheckEditorThemeAction;
import com.rapid.api.framework.domain.page.OpenBuildLogPageAction;
import com.rapid.api.framework.domain.page.OpenPlatformLogPageAction;
import com.rapid.framework.data.Key;

/**
 * 项目实操相关动作键名定义
 *
 * @author Scave
 */
public interface DomainActionKeys {
    /**
     * 检查编辑器主题
     */
    Key<CheckEditorThemeAction> CHECK_EDITOR_THEME = new Key<>(CheckEditorThemeAction.class);

    /**
     * 打开平台日志页面
     */
    Key<OpenPlatformLogPageAction> OPEN_PLATFORM_LOG_PAGE = new Key<>(OpenPlatformLogPageAction.class);

    /**
     * 打开构建日志页面
     */
    Key<OpenBuildLogPageAction> OPEN_BUILD_LOG_PAGE = new Key<>(OpenBuildLogPageAction.class);
}
