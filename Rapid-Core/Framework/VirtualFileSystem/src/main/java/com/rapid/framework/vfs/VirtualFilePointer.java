package com.rapid.framework.vfs;

/**
 * 指针VirtualFile接口，其指向一个真的VirtualFile
 */
public interface VirtualFilePointer {
    /**
     * 获取其指向的真正的VirtualFile
     * @return 真正的VirtualFile
     */
    VirtualFile getPointedFile();
}
