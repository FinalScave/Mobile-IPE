package com.rapid.api.framework.common.intent;

import android.content.Context;
import android.net.Uri;
import android.widget.Toast;

import androidx.annotation.IntDef;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 导入文件的选项
 */
public interface IntentLaunchHandler {
    /**
     * 判断文件是否能被当前导入选项进行导入
     * @param path 文件路径
     */
    boolean canHandleFile(String path);

    /**
     * 判断文件是否能被当前导入选项进行导入
     * @param uri 文件Uri
     */
    boolean canHandleFile(Uri uri);

    /**
     * 导入文件，在{@link #canHandleFile(String) 返回true时会调用该方法}
     * @param context 当前所处环境
     * @param path 文件路径
     */
    void handleFile(Context context, String path, LaunchPresentation presentation);

    /**
     * 导入文件，在{@link #canHandleFile(Uri) 返回true时会调用该方法}
     * @param context 当前所处环境
     * @param uri 文件Uri
     */
    void handleFile(Context context, Uri uri, LaunchPresentation presentation);

    /**
     * 导入文件之后的操作接口
     */
    interface LaunchPresentation {
        /**
         * 进行指定操作，并结束启动界面
         * @param runnable 欲进行的行为
         */
        void run(Runnable runnable);

        /**
         * 显示一个提示，并继续进入App
         * @param message 提示信息
         * @param duration 显示时长，只有两个值: {@link Toast#LENGTH_SHORT},{@link Toast#LENGTH_LONG}
         */
        void enterApp(String message, @Duration int duration);

        /**
         * 显示一个提示，然后退出App
         * @param message 提示信息
         * @param duration 显示时长，只有两个值: {@link Toast#LENGTH_SHORT},{@link Toast#LENGTH_LONG}
         */
        void exitApp(String message, @Duration int duration);
    }

    @IntDef({Toast.LENGTH_SHORT, Toast.LENGTH_LONG})
    @Retention(RetentionPolicy.CLASS)
    @Target({ElementType.PARAMETER, ElementType.FIELD})
    @interface Duration {}
}
