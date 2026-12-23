package com.qiplat.develop.framework.common.crash;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.ArrayMap;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.qiplat.develop.R;
import com.qiplat.develop.page.module.feedback.Feedback;
import com.rapid.api.Platform;
import com.rapid.api.component.widget.window.Windows;
import com.rapid.api.ext.file.PublicPath;
import com.rapid.api.framework.common.CommonDataKeys;
import com.rapid.api.framework.common.CommonServiceKeys;
import com.rapid.api.framework.common.intent.IntentKeys;
import com.rapid.api.framework.common.permission.PermissionService;
import com.rapid.api.framework.domain.DomainDataKeys;
import com.rapid.framework.BackgroundTask;
import com.rapid.framework.data.DataHolder;
import com.rapid.framework.data.notification.Notification;
import com.rapid.framework.data.notification.NotificationAction;
import com.rapid.framework.data.notification.NotificationLevel;
import com.rapid.framework.data.notification.NotificationManager;
import com.rapid.framework.program.jvm.exception.RapidPluginException;
import com.rapid.framework.program.jvm.model.PluginModel;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CrashHandler implements Thread.UncaughtExceptionHandler {
    private static final String TAG = "CrashHandler";
    private static final CrashHandler INSTANCE = new CrashHandler();
    private Thread.UncaughtExceptionHandler defaultHandler;

    private CrashHandler() {
    }

    public static CrashHandler getInstance() {
        return INSTANCE;
    }

    public void init() {
        defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(this);
        installSafeLooper();
    }

    private void installSafeLooper() {
        new Handler(Looper.getMainLooper()).post(() -> {
            while (true) {
                try {
                    Looper.loop();
                } catch (Throwable e) {
                    // 主线程发生异常
                    // 判断是否是严重的系统级异常（如Choreographer/Binder问题），直接放弃
                    if (isSystemCrucialException(e)) {
                        uncaughtException(Looper.getMainLooper().getThread(), e);
                        return;
                    }
                    // 常规业务崩溃
                    try {
                        handleException(e);
                        Toast.makeText(Platform.getApplicationContext(), "App出现异常，已尝试自动恢复", Toast.LENGTH_SHORT).show();
                    } catch (Throwable secondary) {
                        Log.e(TAG, "Exception during handleException", secondary);
                    }
                }
            }
        });
    }

    @Override
    public void uncaughtException(@NonNull Thread thread, @NonNull Throwable throwable) {
        try {
            handleException(throwable);
        } catch (Throwable e) {
            Log.e(TAG, "Error in uncaughtException", e);
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable);
            }
        }
    }

    private void handleException(Throwable e) {
        Log.e(TAG, "Captured Exception: ", e);

        try {
            Windows windowContainer = Platform.getData(DomainDataKeys.WINDOWS);
            if (windowContainer != null) {
                try {
                    windowContainer.saveAll();
                } catch (Exception ignored) {}
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        Activity activity = Platform.getActivity();
        String logPath = null;
        if (activity != null) {
            ArrayMap<String, String> map = new ArrayMap<>();
            collectDeviceInfo(activity, map);
            // 保存到文件
            logPath = saveCrashInfo2File(e, map);
        }

        // 发送通知（允许用户点击查看）
        if (logPath != null) {
            final String finalPath = logPath;
            BackgroundTask.getInstance().post(() -> detailCrash(finalPath));
        }
    }

    /**
     * 判断是否是必须杀进程的底层严重异常
     * 某些系统级异常如果在 loop 中强行 catch，会导致屏幕冻结、无法响应触摸，体验极差
     */
    private boolean isSystemCrucialException(Throwable e) {
        // 后续根据实际情况再增加
        if (e instanceof SecurityException || e.getMessage().contains("Binder")) {
            return true;
        }
        return false;
    }

    private void detailCrash(String crashLogPath) {
        try {
            Context context = Platform.getApplicationContext();
            if (context == null) return;
            NotificationManager notificationManager = Platform.getNotificationManager();
            if (notificationManager == null) return;

            notificationManager.fire(NotificationLevel.ERROR,
                    new Notification(
                            Notification.GROUP_SYSTEM,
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
                                    intent.putExtra(IntentKeys.CRASH_LOG_PATH, crashLogPath);
                                    activity.startActivity(intent);
                                }
                            }}
                    ));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static String collectCrashSaveToFile(Context context, Throwable e) {
        ArrayMap<String, String> map = new ArrayMap<>();
        collectDeviceInfo(context, map);
        return saveCrashInfo2File(e, map);
    }

    private static void collectDeviceInfo(Context context, ArrayMap<String, String> map) {
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_ACTIVITIES);
            if (pi != null) {
                map.put("VERSION_NAME", (pi.versionName == null ? "null" : pi.versionName));
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        map.put("BOARD", Build.BOARD);
        map.put("BRAND", Build.BRAND);
        map.put("SDK_INT", String.valueOf(Build.VERSION.SDK_INT));
    }

    @SuppressLint("SimpleDateFormat")
    private static String saveCrashInfo2File(Throwable ex, ArrayMap<String, String> map) {
        StringBuilder build = new StringBuilder("Scope: ");
        if (ex instanceof RapidPluginException) {
            RapidPluginException pluginException = (RapidPluginException) ex;
            PluginModel model = pluginException.getModel();
            if (model != null) {
                build.append("Plugin\n");
                build.append("Plugin: ").append(model.getName()).append("\n");
                build.append("Path: ").append(model.getProgramDir()).append("\n");
            }
            build.append("Class: ").append(pluginException.className);
        } else {
            build.append("Platform");
        }
        build.append("\n\n");
        build.append("System Info: \n");
        for (int i = 0; i < map.size(); i++) {
            build.append(map.keyAt(i)).append(": ").append(map.valueAt(i)).append("\n");
        }
        build.append("\nDetails: \n");
        Writer writer = new StringWriter();
        PrintWriter printWriter = new PrintWriter(writer);
        ex.printStackTrace(printWriter);
        Throwable cause = ex.getCause();
        while (cause != null) {
            cause.printStackTrace(printWriter);
            cause = cause.getCause();
        }
        printWriter.close();
        build.append(writer.toString());

        String path = null;
        try {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss");
            String name = "crash-" + formatter.format(new Date()) + ".log";
            String crashDirPath = Platform.getSystemPath().getPublicPath(PublicPath.CRASHES);
            path = crashDirPath + File.separator + name;

            PermissionService provider = Platform.getService(CommonServiceKeys.PERMISSION);
            if (provider != null && provider.hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                File dir = new File(crashDirPath);
                if (!dir.exists()) dir.mkdirs();
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(path)) {
                    fos.write(build.toString().getBytes());
                }
                return path;
            }
        } catch (Exception e) {
            Log.e(TAG, "error saving log file", e);
        }
        return path;
    }
}
