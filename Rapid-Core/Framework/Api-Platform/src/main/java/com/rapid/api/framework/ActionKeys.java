package com.rapid.api.framework;

import com.rapid.api.framework.common.CommonActionKeys;
import com.rapid.api.framework.common.quick.OpenBrowserAction;
import com.rapid.api.framework.common.quick.OpenConsoleAction;
import com.rapid.api.framework.common.quick.OpenFileSelectorAction;
import com.rapid.api.framework.common.quick.OpenFileSelectorAction2;
import com.rapid.api.framework.common.startup.EnsureNoMediaAction;
import com.rapid.api.framework.common.theme.GotoDarkModeAction;
import com.rapid.api.framework.common.theme.GotoLightModeAction;
import com.rapid.api.framework.domain.DomainActionKeys;
import com.rapid.api.framework.domain.editor.CheckEditorThemeAction;
import com.rapid.api.framework.domain.page.OpenPlatformLogPageAction;
import com.rapid.api.framework.program.ProgramActionKeys;
import com.rapid.api.framework.program.builtin.LoadBuiltinProgramAction;
import com.rapid.api.framework.program.form.StartPluginPageAction;
import com.rapid.api.framework.program.form.StartPluginPageAction2;
import com.rapid.api.framework.program.form.StartPluginPageAction3;
import com.rapid.api.framework.program.form.StartPluginPageAction4;
import com.rapid.api.framework.project.ProjectActionKeys;
import com.rapid.api.framework.project.primary.OpenProjectAction;
import com.rapid.framework.data.Key;
import com.rapid.framework.data.NonCopyable;

/**
 * Action键名定义
 */
public interface ActionKeys extends NonCopyable {
    /**
     * 打开控制台
     */
    Key<OpenConsoleAction> OPEN_CONSOLE = CommonActionKeys.OPEN_CONSOLE;
    /**
     * 打开文件选择器
     */
    Key<OpenFileSelectorAction> OPEN_FILE_SELECTOR = CommonActionKeys.OPEN_FILE_SELECTOR;
    /**
     * 打开文件选择器
     */
    Key<OpenFileSelectorAction2> OPEN_FILE_SELECTOR2 = CommonActionKeys.OPEN_FILE_SELECTOR2;
    /**
     * 打开浏览器
     */
    Key<OpenBrowserAction> OPEN_BROWSER =  CommonActionKeys.OPEN_BROWSER;

    /**
     * 切换到白天模式
     */
    Key<GotoLightModeAction> GOTO_LIGHT_MODE =  CommonActionKeys.GOTO_LIGHT_MODE;

    /**
     * 切换到夜间模式
     */
    Key<GotoDarkModeAction> GOTO_DARK_MODE =  CommonActionKeys.GOTO_DARK_MODE;

    /**
     * 检查.nomedia文件
     */
    Key<EnsureNoMediaAction> CHECK_NO_MEDIA =  CommonActionKeys.CHECK_NO_MEDIA;

    /**
     * 打开工程的动作
     */
    Key<OpenProjectAction> OPEN_PROJECT = ProjectActionKeys.OPEN_PROJECT;

    /**
     * 检查编辑器主题
     */
    Key<CheckEditorThemeAction> CHECK_EDITOR_THEME = DomainActionKeys.CHECK_EDITOR_THEME;

    /**
     * 打开日志页面
     */
    Key<OpenPlatformLogPageAction> OPEN_LOG_PAGE = DomainActionKeys.OPEN_PLATFORM_LOG_PAGE;

    /**
     * 加载内置微程序组件
     */
    Key<LoadBuiltinProgramAction> LOAD_BUILTIN_PROGRAM = ProgramActionKeys.LOAD_BUILTIN_PROGRAM;

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction> START_FORM = ProgramActionKeys.START_PLUGIN_PAGE;

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction2> START_FORM2 = ProgramActionKeys.START_PLUGIN_PAGE2;

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction3> START_FORM3 = ProgramActionKeys.START_PLUGIN_PAGE3;

    /**
     * 切换插件窗口
     */
    Key<StartPluginPageAction4> START_FORM4 = ProgramActionKeys.START_PLUGIN_PAGE4;
}
