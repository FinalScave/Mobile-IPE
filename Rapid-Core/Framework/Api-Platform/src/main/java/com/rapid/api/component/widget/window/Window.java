package com.rapid.api.component.widget.window;

import android.view.View;

import com.rapid.framework.vfs.VirtualFile;

/**
 * 可多例并存的视图接口
 * @author Scave
 */
public interface Window {
    String CHANNEL_DEFAULT = "default";

    /**
     * 获取View对象
     * @return View对象
     */
    View getView();

    /**
     * 获取窗口名称
     * @return 窗口名称
     */
    String getName();

    /**
     * 获取虚拟文件打开的频道(即虚拟文件以什么形态打开的)
     * @return 频道名称
     */
    String getChannel();

    /**
     * 获取当前打开的虚拟文件
     *
     * @return 返回当前已打开的虚拟文件
     */
    VirtualFile getVirtualFile();

    /**
     * 打开一个虚拟文件
     *
     * @param virtualFile 虚拟文件对象
     */
    void openVirtualFile(VirtualFile virtualFile);

    /**
     * 更新虚拟文件
     *
     * @param virtualFile 新的虚拟文件
     */
    void updateVirtualFile(VirtualFile virtualFile);

    /**
     * 关闭窗口时会调用该方法
     */
    void onClose();
}
