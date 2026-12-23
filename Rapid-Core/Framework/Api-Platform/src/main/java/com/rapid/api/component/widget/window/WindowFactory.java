package com.rapid.api.component.widget.window;

import com.rapid.framework.vfs.VirtualFile;

/**
 * 创建代码窗口视图接口
 * @author Scave
 */
public interface WindowFactory {
    /**
     * 根据虚拟文件创建Window实例
     *
     * @param virtualFile 虚拟文件
     * @return 返回Window实例
     */
    Window create(VirtualFile virtualFile);
}
