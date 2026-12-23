package com.rapid.framework.program;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.util.function.Consumer;

import java.io.File;
import java.util.List;

/**
 * 微程序管理器
 * @author Scave
 */
public interface ProgramManager {

    /**
     * 获取所有微程序包装对象
     */
    List<ProgramWrapper<?,?,?>> getProgramWrappers();

    /**
     * 添加一个微程序
     */
    void addProgram(ProgramWrapper<?,?,?> wrapper);

    /**
     * 从文件夹扫描微程序
     * @param context 宿主的Context
     * @param storageDir 微程序目录
     * @param listener 监听器
     */
    void scanProgramsFromDir(Context context, File storageDir, OnProgramScanListener listener);

    /**
     * 安装微程序
     * @param context 宿主的Context
     * @param path 微程序路径
     * @param listener 监听器
     */
    void installProgram(Context context, String path, ProgramInstaller.InstallProgramCallback listener);

    /**
     * 安装微程序
     * @param context 宿主的Context
     * @param uri 微程序Uri
     * @param listener 监听器
     */
    void installProgram(Context context, Uri uri, ProgramInstaller.InstallProgramCallback listener);

    /**
     * 卸载微程序
     * @param wrapper 微程序包装器
     */
    void uninstallProgram(ProgramWrapper<?,?,?> wrapper);

    /**
     * 激活所有微程序
     */
    void activateAllPrograms(OnProgramActivateListener listener);

    /**
     * 激活指定微程序
     */
    void activateProgram(ProgramWrapper<?,?,?> wrapper);

    /**
     * 立即停用指定微程序
     */
    boolean deactivateProgram(ProgramWrapper<?,?,?> wrapper);

    /**
     * 通知插件UI已经处于可见状态，可以做和UI有关资源的初始化
     */
    void notifyPluginOnUiVisible();

    /**
     * 根据包名移除指定微程序
     * @param id 微程序ID
     */
    void removeProgram(String id);

    /**
     * 遍历微程序
     */
    void forEachProgram(Consumer<ProgramWrapper<?,?,?>> consumer);

    /**
     * 是否存在任意微程序
     */
    boolean hasAnyProgram();

    /**
     * 是否有指定微程序
     */
    boolean hasProgram(String id);

    /**
     * 查找指定微程序包装器
     * @param id 微程序ID
     */
    ProgramWrapper<?,?,?> findProgramWrapper(String id);

    /**
     * 查找指定微程序
     * @param id 微程序ID
     */
    Program<?> findProgram(String id);

    /**
     * 验证微程序是否为官方认证
     * @param programPath 微程序地址
     */
    void validateProgram(String programPath, ProgramValidator.OnProgramValidateListener listener);

    /**
     * 微程序扫描监听器
     */
    public interface OnProgramScanListener {
        /**
         * 微程序扫描成功
         *
         * @param wrapper 载入成功的微程序对象
         */
        void onScanSuccess(@NonNull ProgramWrapper<?,?,?> wrapper);

        /**
         * 扫描失败
         *
         * @param message 失败信息
         */
        void onScanFailure(String message);
    }

    /**
     * 微程序激活监听器
     */
    public interface OnProgramActivateListener {
        /**
         * 微程序激活成功
         *
         * @param wrapper 载入成功的微程序对象
         */
        void onActivateSuccess(@NonNull ProgramWrapper<?,?,?> wrapper);

        /**
         * 激活失败
         *
         * @param message 失败信息
         */
        void onActivateFailure(@NonNull ProgramWrapper<?,?,?> wrapper, String message);
    }
}
