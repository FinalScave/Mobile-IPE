package com.qiplat.open.ui.widget.selector.file;

import android.graphics.drawable.Drawable;

/**
 * 图标提供接口
 */
public interface IconProvider {
    /**
     * 上一级操作项的图标
     */
    Drawable getControlUpwardIcon();

    /**
     * 操作菜单的图标
     */
    Drawable getControlActionIcon();

    /**
     * 默认的文件图标
     */
    Drawable getDefaultFileIcon();

    /**
     * 默认的文件夹图标
     */
    Drawable getDefaultDirectoryIcon();

    /**
     * 根据FileItem设置图标
     */
    Drawable provideIcon(FileItem fileItem);
}
