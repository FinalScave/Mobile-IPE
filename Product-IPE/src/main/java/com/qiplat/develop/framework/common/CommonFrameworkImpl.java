package com.qiplat.develop.framework.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.ArrayMap;

import com.qiplat.cloud.protocol.IPE;
import com.qiplat.cloud.service.CloudContext;
import com.qiplat.cloud.service.CloudService;
import com.qiplat.cloud.service.CloudServiceImpl;
import com.qiplat.develop.App;
import com.qiplat.develop.AppConfig;
import com.qiplat.develop.BuildConfig;
import com.qiplat.develop.R;
import com.qiplat.develop.framework.InternalActionKeys;
import com.qiplat.develop.framework.common.activity.ExitAppAction;
import com.qiplat.develop.framework.common.command.CommandServiceImpl;
import com.qiplat.develop.framework.common.crash.Cockroach;
import com.qiplat.develop.framework.common.crash.CrashHandler;
import com.qiplat.develop.framework.common.credential.CredentialManagerImpl;
import com.qiplat.develop.framework.common.icon.IconServiceImpl;
import com.qiplat.develop.framework.common.intent.IntentLaunchServiceImpl;
import com.qiplat.develop.framework.common.interaction.HyperLinkServiceImpl;
import com.qiplat.develop.framework.common.interaction.UserInputServiceImpl;
import com.qiplat.develop.framework.common.interaction.SearchServiceImpl;
import com.qiplat.develop.framework.common.permission.PermissionServiceImpl;
import com.qiplat.develop.framework.common.quick.QuickPageServiceImpl;
import com.qiplat.develop.framework.common.setting.SettingsServiceImpl;
import com.qiplat.develop.framework.common.startup.CheckUpdateAction;
import com.qiplat.develop.framework.common.startup.CheckUserLicenseAction;
import com.qiplat.develop.framework.common.startup.StartupServiceImpl;
import com.qiplat.develop.framework.common.theme.AppThemeServiceImpl;
import com.qiplat.develop.page.module.feedback.Feedback;
import com.rapid.api.Platform;
import com.rapid.api.Unit;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.CommonFramework;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.common.setting.SettingsService;
import com.rapid.api.framework.common.startup.StartupService;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.api.logging.DelegateLogger;
import com.rapid.api.logging.Logger;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.Rapid;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.Notification;
import com.rapid.framework.data.notification.NotificationAction;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.data.notification.NotificationManager;
import com.rapid.util.android.OSUtils;

/**
 * 通常框架类
 */
public final class CommonFrameworkImpl implements CommonFramework {

    public CommonFrameworkImpl(Context context) {
        initialize(context);
    }

    @Override
    public void dispose() {

    }

    @Override
    public String getIdentifier() {
        return Unit.COMMON.name;
    }

    public void initialize(Context context) {
        Rapid framework = App.CORE;
        //崩溃处理
        //CrashHandler.getInstance().init();
        Cockroach.getInstance().install((thread, e) -> {
            saveDomainWindows();
            String logPath = CrashHandler.collectCrashSaveToFile(Platform.getApplicationContext(), e);
            showCrashNotification(logPath);
        });

        //设置功能提供器
        SettingsService settingsProvider = new SettingsServiceImpl();
        framework.registerService(CommonServiceKeys.SETTINGS, settingsProvider);

        //初始化功能提供器
        StartupService startupProvider = new StartupServiceImpl();
        framework.registerService(CommonServiceKeys.STARTUP, startupProvider);

        //导入文件功能提供器
        framework.registerService(CommonServiceKeys.INTENT_LAUNCH, new IntentLaunchServiceImpl());

        //APP主题功能提供器
        framework.registerService(CommonServiceKeys.APP_THEME, new AppThemeServiceImpl());

        //快捷功能提供器
        framework.registerService(CommonServiceKeys.QUICK_PAGE, new QuickPageServiceImpl());

        //权限功能提供器
        framework.registerService(CommonServiceKeys.PERMISSION, new PermissionServiceImpl());

        //图标提供器
        framework.registerService(CommonServiceKeys.ICON, new IconServiceImpl());

        // 命令
        framework.registerService(CommonServiceKeys.COMMAND, new CommandServiceImpl());
        // 交互
        framework.registerService(CommonServiceKeys.USER_INPUT, new UserInputServiceImpl());
        framework.registerService(CommonServiceKeys.SEARCH, new SearchServiceImpl());
        framework.registerService(CommonServiceKeys.HYPER_LINK, new HyperLinkServiceImpl());
        framework.registerService(CommonServiceKeys.CREDENTIAL, new CredentialManagerImpl());
        // 云服务
        framework.registerService(CloudService.KEY, new CloudServiceImpl(
                new CloudContext(context, getClientType(), AppConfig.Web.URL_HELP, OSUtils.getAndroidId(context))));

        //设置UI应用层交互Logger
        Logger logger = new DelegateLogger();
        framework.putData(CommonDataKeys.LOGGER, logger);

        // 注册内置的一些Action
        framework.registerAction(InternalActionKeys.EXIT_APP, new ExitAppAction());
        framework.registerAction(InternalActionKeys.CHECK_UPDATE, new CheckUpdateAction());
        framework.registerAction(InternalActionKeys.CHECK_USER_LICENSE, new CheckUserLicenseAction());
    }

    public static IPE.ClientType getClientType() {
        if ("tiecode".equals(BuildConfig.FLAVOR)) {
            return IPE.ClientType.TIECODE;
        } else if ("studio".equals(BuildConfig.FLAVOR)) {
            return IPE.ClientType.STUDIO;
        } else {
            return IPE.ClientType.UNRECOGNIZED;
        }
    }

    private void saveDomainWindows() {
        try {
            Windows windowContainer = App.CORE.getData(DomainDataKeys.WINDOWS);
            if (windowContainer != null) {
                try {
                    windowContainer.saveAll();
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showCrashNotification(String logPath) {
        if (logPath == null) {
            return;
        }
        BackgroundTask.getInstance().post(() -> {
            try {
                Context context = Platform.getApplicationContext();
                if (context == null) {
                    return;
                }
                NotificationManager notificationManager = Platform.getNotificationManager();
                if (notificationManager == null) {
                    return;
                }
                Notification notification = new Notification(Notification.GROUP_SYSTEM,
                        "appCrash",
                        context.getString(R.string.text_app_crash),
                        context.getString(R.string.text_app_crash_desc),
                        new NotificationAction[]{new NotificationAction() {
                            @Override
                            public String getTitle() {
                                return Platform.getApplicationContext().getString(R.string.text_app_crash_detail);
                            }

                            @Override
                            public void perform(DataHolder arg) {
                                Activity activity = arg.getData(CommonDataKeys.ACTIVITY);
                                if (activity == null) return;
                                Intent intent = new Intent(activity, Feedback.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                intent.putExtra(IntentKeys.CRASH_LOG_PATH, logPath);
                                activity.startActivity(intent);
                            }
                        }});
                notificationManager.fire(NotificationLevel.ERROR, notification);
            } catch (Throwable ex) {
                ex.printStackTrace();
            }
        });
    }
}
