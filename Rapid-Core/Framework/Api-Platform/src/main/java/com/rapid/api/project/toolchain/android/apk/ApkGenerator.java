package com.rapid.api.project.toolchain.android.apk;

import com.rapid.api.project.toolchain.Tool;

/**
 * Apk生成器接口
 */
public interface ApkGenerator extends Tool {
    /**
     * 生成Apk
     * @param params Apk生成参数
     * @param callback 执行时输出回调
     */
    void generateApk(ApkGeneratingParams params, OnExecutionCallback callback) throws Exception;
}
