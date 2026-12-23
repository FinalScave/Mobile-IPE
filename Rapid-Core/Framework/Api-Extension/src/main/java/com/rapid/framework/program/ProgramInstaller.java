package com.rapid.framework.program;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rapid.framework.program.wrapper.ProgramWrapper;

/**
 * 微程序组件安装器接口
 */
public interface ProgramInstaller {
    /**
     * 安装微程序
     * @param path 微程序路径，如果是RPC服务，则是地址和端口
     * @param callback 安装回调
     */
    void install(Context context, String path, InstallProgramCallback callback);

    /**
     * 安装微程序
     * @param uri 微程序Uri
     * @param callback 安装回调
     */
    void install(Context context, Uri uri, InstallProgramCallback callback);

    /**
     * 从assets安装微程序
     * @param path 微程序assets路径
     * @param callback 安装回调
     */
    void installFromAsset(Context context, String path, InstallProgramCallback callback);

    /**
     * 微程序安装监听器
     */
    public interface InstallProgramCallback {

        /**
         * 安装成功
         *
         * @param wrapper 微程序信息
         * @param needReboot 是否需要重启
         */
        void onSuccess(@NonNull ProgramWrapper<?,?,?> wrapper, boolean needReboot);

        /**
         * 微程序安装失败
         *
         * @param msg 失败信息
         */
        void onFailure(@Nullable String msg);
    }
}

