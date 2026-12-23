package com.rapid.api.project.structure;

import android.graphics.drawable.Drawable;

import com.rapid.framework.vfs.VirtualFile;

/**
 * 工程结构对象接口
 * @author Scave
 */
public interface PSObject extends Comparable<PSObject> {
    /**
     * 获取虚拟文件
     */
    VirtualFile getVirtualFile();

    /**
     * 是否为目录
     * @return 返回真或假
     */
    boolean isDirectory();

    /**
     * 获取对象名称
     * @return 对象名称文本
     */
    String getName();

    /**
     * 获取文件扩展名
     * @return 文件扩展名
     */
    String getExtension();

    /**
     * 获取工程结构对象的图标
     * @return 可绘制资源图像
     */
    Drawable getIcon();

    /**
     * 判断对否为可展开的结构对象
     */
    boolean isExpandable();

    @Override
    boolean equals(Object o);

    @Override
    int hashCode();
}
