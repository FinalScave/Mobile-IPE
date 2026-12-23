package com.rapid.api.framework.common;

import com.rapid.api.framework.common.command.CommandService;
import com.rapid.api.framework.common.credential.CredentialManager;
import com.rapid.api.framework.common.icon.IconService;
import com.rapid.api.framework.common.intent.IntentLaunchService;
import com.rapid.api.framework.common.interaction.HyperLinkService;
import com.rapid.api.framework.common.interaction.SearchService;
import com.rapid.api.framework.common.interaction.UserInputService;
import com.rapid.api.framework.common.permission.PermissionService;
import com.rapid.api.framework.common.quick.QuickPageService;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.api.framework.common.startup.StartupService;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.framework.data.Key;

/**
 * 基础的Provider键名
 *
 * @author Scave
 */
public interface CommonServiceKeys {
    /**
     * 权限功能提供器
     */
    Key<PermissionService> PERMISSION = new Key<>(PermissionService.class);

    /**
     * 图标提供器
     */
    Key<IconService> ICON = new Key<>(IconService.class);

    /**
     * 软件主题功能提供器
     */
    Key<AppThemeService> APP_THEME = new Key<>(AppThemeService.class);

    /**
     * 快捷页面提供器
     */
    Key<QuickPageService> QUICK_PAGE = new Key<>(QuickPageService.class);

    /**
     * 启动初始化功能提供器
     */
    Key<StartupService> STARTUP = new Key<>(StartupService.class);

    /**
     * 设置功能提供器
     */
    Key<SettingsService> SETTINGS = new Key<>(SettingsService.class);

    /**
     * Intent打开文件启动功能提供器
     */
    Key<IntentLaunchService> INTENT_LAUNCH = new Key<>(IntentLaunchService.class);

    /**
     * 命令模式功能提供器
     */
    Key<CommandService> COMMAND = new Key<>(CommandService.class);

    /**
     * 用户交互功能提供器
     */
    Key<UserInputService> USER_INPUT = new Key<>(UserInputService.class);

    /**
     * 搜索功能提供器
     */
    Key<SearchService> SEARCH = new Key<>(SearchService.class);

    /**
     * 超链接功能提供器
     */
    Key<HyperLinkService> HYPER_LINK = new Key<>(HyperLinkService.class);

    /**
     * 钥匙串存储
     */
    Key<CredentialManager> CREDENTIAL = new Key<>(CredentialManager.class);
}
