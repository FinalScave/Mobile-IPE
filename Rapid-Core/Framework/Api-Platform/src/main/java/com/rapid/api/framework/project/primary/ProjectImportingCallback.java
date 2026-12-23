package com.rapid.api.framework.project.primary;

import androidx.annotation.NonNull;

import com.rapid.api.project.preview.DefaultProjectPreview;

/**
 * 工程导入监听器
 */
public interface ProjectImportingCallback {
    /**
     * 导入成功
     *
     * @param project 工程
     */
    void onSuccess(@NonNull DefaultProjectPreview project);

    /**
     * 导入失败
     */
    void onFailure();
}