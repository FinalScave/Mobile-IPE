package com.qiplat.develop;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.qiplat.develop.framework.AndroidSystemPath;
import com.qiplat.develop.framework.SystemNotificationProvider;
import com.qiplat.develop.framework.common.CommonFrameworkImpl;
import com.qiplat.develop.framework.domain.DomainFrameworkImpl;
import com.qiplat.develop.framework.program.ProgramFrameworkImpl;
import com.qiplat.develop.framework.project.ProjectFrameworkImpl;
import com.rapid.android.ui.widget.webkit.X5WebView;
import com.rapid.api.Platform;
import com.rapid.api.Unit;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.theme.AppThemeService;
import com.rapid.api.framework.program.ProgramServiceKeys;
import com.rapid.api.framework.program.builtin.ProgramService;
import com.rapid.extension.impl.DefaultExtensions;
import com.rapid.framework.Rapid;
import com.rapid.framework.annotation.NativeCall;
import com.rapid.program.impl.manager.ProgramManagerImpl;

import rikka.shizuku.ShizukuProvider;

/**
 * 用于存一些静态信息
 *
 * @author Mobile IPE Co-owners
 * @date 2020/10/22 1:52 PM
 */
public final class App extends Application {
    public final static Rapid CORE = Rapid.getInstance();
    /**
     * 插件是否已初始化
     */
    public static volatile boolean pluginInitialized = false;
    /*public static IMultiProjectService multiProjectService;
    private static final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            multiProjectService = IMultiProjectService.Stub.asInterface(service);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            multiProjectService = null;
        }
    };*/
    private boolean hasCalledOnUiVisible = false;

    @SuppressLint("MissingSuperCall")
    @Override
    public void onCreate() {
        setupFramework();
        initPlugins();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        // 多线程应用使用Shizuku需要加上
        ShizukuProvider.requestBinderForNonProviderProcess(this);
        ShizukuProvider.enableMultiProcessSupport(true);
    }

    /**
     * 初始化框架
     */
    public void setupFramework() {
        //结绳和Studio要修改一下SystemPath
        if (AppConfig.isTiecode()) {
            CORE.setSystemPath(
                    new AndroidSystemPath("Tiecode", BuildConfig.APPLICATION_ID));
        } else if (AppConfig.isStudio()) {
            CORE.setSystemPath(
                    new AndroidSystemPath("QiStudio", BuildConfig.APPLICATION_ID));
        }
        //注册Application Context
        CORE.putWeakData(CommonDataKeys.APPLICATION_CONTEXT, this);
        //注册通常功能框架
        CORE.registerFramework(Unit.Keys.COMMON, new CommonFrameworkImpl(this));
        //注册工程框架
        CORE.registerFramework(Unit.Keys.PROJECT, new ProjectFrameworkImpl(this));
        //领域功能框架
        CORE.registerFramework(Unit.Keys.DOMAIN, new DomainFrameworkImpl());
        //注册插件框架
        CORE.registerFramework(Unit.Keys.PROGRAM, new ProgramFrameworkImpl());
        //注册内置扩展点
        DefaultExtensions.registerDefaults();

       /* Intent intent = new Intent(this, MultiProjectService.class);
        bindService(intent, serviceConnection, BIND_AUTO_CREATE);*/

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                // 在首个界面可见时通知插件
                if (!hasCalledOnUiVisible) {
                    ProgramManagerImpl.getInstance().notifyPluginOnUiVisible();
                    hasCalledOnUiVisible = true;
                }
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {

            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {

            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {

            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {

            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {

            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
            }
        });
    }

    /**
     * 载入插件
     */
    @NativeCall
    public static void initPlugins() {
        if (App.pluginInitialized) {
            return;
        }
        App.pluginInitialized = true;
        ProgramService programService = CORE.getService(ProgramServiceKeys.PROGRAM);
        //安装内置插件
        DefaultPlugins.installInternalPlugins(Platform.getApplicationContext());
        //加载所有微程序组件
        programService.loadBuiltinProgram();
        programService.loadInternalProgram();
        programService.loadThirdPartyPrograms();
        //激活所有微程序
        programService.activateAllPrograms();
        //初始化主题
        AppThemeService appThemeService = CORE.getService(CommonServiceKeys.APP_THEME);
        appThemeService.initialize();

        // 初始化内置插件功能
        DefaultPlugins.assemble();
        // 初始化X5内核
        X5WebView.initX5Core();
        // 添加系统通知支持
        CORE.getNotificationManager().addNotificationListener(new SystemNotificationProvider());
        // 初始化JNotify
        //JNotify.init(System.out::println);
    }
}
