package com.rapid.api.framework;

import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.command.CommandService;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.common.intent.IntentLaunchService;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.api.framework.common.interaction.UserInputService;
import com.rapid.api.framework.common.interaction.SearchService;
import com.rapid.api.framework.common.permission.PermissionService;
import com.rapid.api.framework.common.quick.QuickPageService;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.api.framework.common.startup.StartupService;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.domain.editor.EditorCodeMenuService;
import com.rapid.api.framework.domain.editor.EditorTextMenuService;
import com.rapid.api.framework.domain.editor.EditorThemeService;
import com.rapid.api.framework.domain.menu.DomainMenuService;
import com.rapid.api.framework.domain.page.DomainPageService;
import com.rapid.api.framework.domain.window.TabMenuService;
import com.rapid.api.framework.domain.window.WindowService;
import com.rapid.api.framework.program.ProgramServiceKeys;
import com.rapid.api.framework.program.builtin.ProgramService;
import com.rapid.api.framework.program.form.PluginPageService;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.component.ComponentManager;
import com.rapid.api.framework.project.file.FileMenuService;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.api.framework.project.file.ProjectStructureService;
import com.rapid.api.framework.project.spelling.SpellingCheckerService;
import com.rapid.api.framework.project.toolchain.ToolchainService;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.NonCopyable;

/**
 * 服务的键名定义
 */
public interface ServiceKeys extends NonCopyable {
    /**
     * 权限功能服务
     */
    Key<PermissionService> PERMISSION = CommonServiceKeys.PERMISSION;

    /**
     * 图标提供器
     */
    Key<IconService> ICON = CommonServiceKeys.ICON;

    /**
     * 软件主题功能提供器
     */
    Key<AppThemeService> APP_THEME = CommonServiceKeys.APP_THEME;

    /**
     * 快捷页面提供器
     */
    Key<QuickPageService> QUICK_PAGE = CommonServiceKeys.QUICK_PAGE;

    /**
     * 启动初始化功能提供器
     */
    Key<StartupService> STARTUP = CommonServiceKeys.STARTUP;

    /**
     * 设置功能提供器
     */
    Key<SettingsService> SETTINGS = CommonServiceKeys.SETTINGS;

    /**
     * Intent打开文件启动功能提供器
     */
    Key<IntentLaunchService> INTENT_LAUNCH = CommonServiceKeys.INTENT_LAUNCH;

    /**
     * 命令模式功能提供器
     */
    Key<CommandService> COMMAND = CommonServiceKeys.COMMAND;

    /**
     * 用户交互功能提供器
     */
    Key<UserInputService> USER_INPUT = CommonServiceKeys.USER_INPUT;

    /**
     * 搜索功能提供器
     */
    Key<SearchService> SEARCH = CommonServiceKeys.SEARCH;

    /**
     * 超链接功能提供器
     */
    Key<HyperLinkService> HYPER_LINK = CommonServiceKeys.HYPER_LINK;

    /**
     * 钥匙串
     */
    Key<CredentialManager> CREDENTIAL = CommonServiceKeys.CREDENTIAL;

    /**
     * 编程语言
     */
    Key<LanguageManager> LANGUAGE = ProjectServiceKeys.LANGUAGE;

    /**
     * 项目结构管理功能
     */
    Key<ProjectStructureService> STRUCTURE = ProjectServiceKeys.STRUCTURE;

    /**
     * 项目文件类型功能
     */
    Key<ProjectFileExtender> FILE_TYPE = ProjectServiceKeys.FILE_EXTENSION;

    /**
     * 项目文件菜单功能
     */
    Key<FileMenuService> FILE_MENU = ProjectServiceKeys.FILE_MENU;
    /**
     * 拼写检查功能
     */
    Key<SpellingCheckerService> SPELLING_CHECKER = ProjectServiceKeys.SPELLING_CHECKER;
    /**
     * 组件管理器
     */
    Key<ComponentManager> COMPONENT = ProjectServiceKeys.COMPONENT;
    /**
     * 工具链服务
     */
    Key<ToolchainService> TOOLCHAIN = ProjectServiceKeys.TOOLCHAIN;

    /**
     * 编辑界面菜单
     */
    Key<DomainMenuService> MENU = DomainServiceKeys.MENU;

    /**
     * 编辑界面工具页
     */
    Key<DomainPageService> PAGE = DomainServiceKeys.PAGE;

    /**
     * 多窗口
     */
    Key<WindowService> WINDOW = DomainServiceKeys.WINDOW;

    /**
     * 窗口Tab栏菜单
     */
    Key<TabMenuService> TAB_MENU = DomainServiceKeys.TAB_MENU;

    /**
     * 编辑器主题
     */
    Key<EditorThemeService> EDITOR_THEME = DomainServiceKeys.EDITOR_THEME;

    /**
     * 编辑器代码操作菜单
     */
    Key<EditorCodeMenuService> EDITOR_CODE_MENU = DomainServiceKeys.EDITOR_CODE_MENU;

    /**
     * 编辑器文本操作菜单
     */
    Key<EditorTextMenuService> EDITOR_TEXT_MENU = DomainServiceKeys.EDITOR_TEXT_MENU;

    /**
     * 微程序功能提供器
     */
    Key<ProgramService> PROGRAM = ProgramServiceKeys.PROGRAM;

    /**
     * 插件窗口提供器
     */
    Key<PluginPageService> PLUGIN_PAGE = ProgramServiceKeys.PLUGIN_PAGE;
}
