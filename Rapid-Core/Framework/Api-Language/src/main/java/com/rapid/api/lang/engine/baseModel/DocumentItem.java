package com.rapid.api.lang.engine.baseModel;

import com.rapid.framework.vfs.VirtualFile;

/**
 * 指向一个虚拟文件，并包含其版本信息等
 * @author Scave
 */
public class DocumentItem {

    /**
     * 指向的虚拟文件
     */
    public VirtualFile virtualFile;

    /**
     * 语言ID
     */
    public String languageId;

    /**
     * Session的版本
     */
    public int version;

    /**
     * Session的内容
     */
    public String text;
}
