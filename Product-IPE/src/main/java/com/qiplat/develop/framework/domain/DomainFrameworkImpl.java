package com.qiplat.develop.framework.domain;

import com.qiplat.develop.App;
import com.qiplat.develop.framework.domain.editor.EditorCodeMenuServiceImpl;
import com.qiplat.develop.framework.domain.editor.EditorTextMenuServiceImpl;
import com.qiplat.develop.framework.domain.editor.EditorThemeServiceImpl;
import com.qiplat.develop.framework.domain.menu.DomainEditMenuServiceImpl;
import com.qiplat.develop.framework.domain.menu.DomainMenuServiceImpl;
import com.qiplat.develop.framework.domain.page.DefaultOpenBuildLogPageAction;
import com.qiplat.develop.framework.domain.page.DefaultOpenPlatformLogPageAction;
import com.qiplat.develop.framework.domain.page.DomainPageServiceImpl;
import com.qiplat.develop.framework.domain.window.TabMenuServiceImpl;
import com.qiplat.develop.framework.domain.window.WindowServiceImpl;
import com.rapid.api.Unit;
import com.rapid.api.framework.domain.DomainActionKeys;
import com.rapid.api.framework.domain.DomainFramework;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.framework.Rapid;

/**
 * 代码相关功能框架类
 */
public final class DomainFrameworkImpl implements DomainFramework {

    public DomainFrameworkImpl() {
        initialize();
    }

    @Override
    public void dispose() {

    }

    @Override
    public String getIdentifier() {
        return Unit.DOMAIN.name;
    }

    public void initialize() {
        Rapid framework = App.CORE;

        EditorThemeService themeProvider = new EditorThemeServiceImpl();
        framework.registerService(DomainServiceKeys.EDITOR_THEME, themeProvider);

        framework.registerService(DomainServiceKeys.MENU, new DomainMenuServiceImpl());
        framework.registerService(DomainServiceKeys.EDIT_MENU, new DomainEditMenuServiceImpl());
        framework.registerService(DomainServiceKeys.EDITOR_CODE_MENU, new EditorCodeMenuServiceImpl());
        framework.registerService(DomainServiceKeys.EDITOR_TEXT_MENU, new EditorTextMenuServiceImpl());
        framework.registerService(DomainServiceKeys.WINDOW, new WindowServiceImpl());
        framework.registerService(DomainServiceKeys.TAB_MENU, new TabMenuServiceImpl());
        framework.registerService(DomainServiceKeys.PAGE, new DomainPageServiceImpl());
        framework.registerAction(DomainActionKeys.OPEN_PLATFORM_LOG_PAGE, new DefaultOpenPlatformLogPageAction());
        framework.registerAction(DomainActionKeys.OPEN_BUILD_LOG_PAGE, new DefaultOpenBuildLogPageAction());
    }

}
