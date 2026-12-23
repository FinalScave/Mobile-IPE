package com.rapid.api.project.toolchain.android.manifest;

import com.rapid.api.project.toolchain.Tool;

/**
 * AndroidManifest.xml合并工具接口
 */
public interface ManifestMerger extends Tool {
    /**
     * 合并清单文件
     * @param params 合并参数
     * @param callback 日志输出回调
     */
    void merge(ManifestMergeParams params, OnExecutionCallback callback);
}
