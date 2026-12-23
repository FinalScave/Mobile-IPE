package com.rapid.api.project.event;

import com.rapid.framework.event.Event;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 工程文件相关事件
 * @author Scave
 */
public interface ProjectFileEvent extends Event {
    /**
     * 文件即将被重命名
     *
     * @param virtualFile 被重命名的文件
     */
    void beforeRenaming(VirtualFile virtualFile);

    /**
     * 文件已经被重命名
     *
     * @param oldVirtualFile 被重命名的文件
     * @param newVirtualFile 重命名后产生的新文件
     */
    void afterRenaming(VirtualFile oldVirtualFile, VirtualFile newVirtualFile);

    /**
     * 文件即将创建
     * @param parent 所处目录
     * @param filename 文件名
     */
    void beforeCreation(VirtualFile parent, String filename);

    /**
     * 文件被创建
     * @param parent 所处目录
     * @param virtualFile 被创建的文件
     */
    void afterCreation(VirtualFile parent, VirtualFile virtualFile);

    /**
     * 文件将被删除
     */
    void beforeDeletion(VirtualFile virtualFile);

    /**
     * 文件被删除
     */
    void afterDeletion(VirtualFile virtualFile);
}
