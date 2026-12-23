package com.rapid.api.framework.domain;

import com.rapid.api.framework.domain.editor.EditorCodeMenuService;
import com.rapid.api.framework.domain.editor.EditorTextMenuService;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.api.framework.domain.menu.DomainEditMenuService;
import com.rapid.api.framework.project.spelling.SpellingCheckerService;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.api.framework.domain.window.TabMenuService;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.framework.data.Key;

public interface DomainServiceKeys {
    /**
     * 编辑界面菜单
     */
    Key<DomainMenuService> MENU = new Key<>(DomainMenuService.class);
    /**
     * 编辑界面编辑菜单
     */
    Key<DomainEditMenuService> EDIT_MENU = new Key<>(DomainEditMenuService.class);

    /**
     * 编辑界面工具页
     */
    Key<DomainPageService> PAGE = new Key<>(DomainPageService.class);

    /**
     * 多窗口
     */
    Key<WindowService> WINDOW = new Key<>(WindowService.class);

    /**
     * 窗口Tab栏菜单
     */
    Key<TabMenuService> TAB_MENU = new Key<>(TabMenuService.class);

    /**
     * 编辑器主题
     */
    Key<EditorThemeService> EDITOR_THEME = new Key<>(EditorThemeService.class);

    /**
     * 编辑器代码操作菜单
     */
    Key<EditorCodeMenuService> EDITOR_CODE_MENU = new Key<>(EditorCodeMenuService.class);

    /**
     * 编辑器文本操作菜单
     */
    Key<EditorTextMenuService> EDITOR_TEXT_MENU = new Key<>(EditorTextMenuService.class);
}
