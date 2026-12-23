package com.rapid.api.lang.engine;

import com.rapid.api.lang.engine.baseModel.TextChange;
import com.rapid.api.project.Project;
import com.rapid.framework.annotation.Experimental;
import com.rapid.framework.annotation.Unstable;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 代码服务引擎的环境
 */
public interface LanguageContext {
    /**
     * 获取虚拟文件不断变化的内容,
     * 用户在编辑器输入内容，并不会将内容同步到虚拟文件，只有文件保存后{@link VirtualFile#asString()} 才会得到更新的内容,
     * 而{@link LanguageContext}会实时同步虚拟文件的动态内容，所以可以通过该接口获取虚拟文件的最新内容
     * @param virtualFile 指定要获取内容的虚拟文件
     * @return session的最新内容
     */
    String getDynamicContent(VirtualFile virtualFile);

    /**
     * 打开工程
     * @param project 当前打开的工程
     */
    void dipOpenProject(Project project);

    /**
     * 关闭工程
     * @param project 关闭已打开的工程
     */
    void didCloseProject(Project project);

    /**
     * 文件内容改变
     * @param virtualFile 虚拟文件
     * @param newText 改变后的文本
     */
    @Experimental
    @Unstable
    void didChangeDocumentContent(VirtualFile virtualFile, String newText);

    /**
     * 文件内容改变，本方法为增量更新方法，会将变动的内容同步过来，本类中需对内容进行增量patch
     * @param virtualFile 虚拟文件
     * @param textChange 发生改变的文本
     */
    @Experimental
    @Unstable
    void didChangeDocumentContent(VirtualFile virtualFile, TextChange textChange);

    /**
     * 通知语言服务指定虚拟文件已被持久化
     */
    void didSaveDocument(VirtualFile virtualFile);

    /**
     * 通知语言服务指定虚拟文件被关闭
     */
    void didCloseDocument(VirtualFile virtualFile);

    /**
     * 通知语言服务工程的文件发生变更（创建）
     */
    void didCreateWorkspaceFile(VirtualFile virtualFile);

    /**
     * 通知语言服务工程的文件发生变更（删除）
     */
    void didDeleteWorkspaceFile(VirtualFile virtualFile);

    /**
     * 通知语言服务，工程文件被重命名
     */
    void didRenameWorkspaceFile(VirtualFile oldVirtualFile, VirtualFile newVirtualFile);
}
