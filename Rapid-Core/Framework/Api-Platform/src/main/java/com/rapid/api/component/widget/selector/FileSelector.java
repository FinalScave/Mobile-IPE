package com.rapid.api.component.widget.selector;

import java.io.File;

/**
 * 文件选择器接口
 */
public interface FileSelector {
    /**
     * 更新当前目录
     */
    void updateCurrentDir(File dir);

    /**
     * 文件选择回调
     */
    interface FileCallback {
        /**
         * 当选中文件时触发该回调
         * @param path 文件(夹)路径
         */
        void onSelect(String path);
    }
}
