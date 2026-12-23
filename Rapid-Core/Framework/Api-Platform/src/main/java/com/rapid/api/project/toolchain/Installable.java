package com.rapid.api.project.toolchain;

import android.content.Context;

import java.io.IOException;

/**
 * 可被安装到本地的工具链组件接口
 */
public interface Installable {
    /**
     * 工具链是否已安装
     */
    boolean isInstalled(Context context);

    /**
     * 立即安装工具链
     */
    void install(Context context) throws IOException;
}
