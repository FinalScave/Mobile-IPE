package com.rapid.api.project;

import com.rapid.api.project.structure.DefaultFileExtender;
import com.rapid.framework.vfs.VirtualFile;

/**
 * 基础文件管理器
 */
public abstract class BaseProjectFileManager<T extends Project> extends DefaultFileExtender
        implements ProjectFileManager<T> {

    @Override
    public void beforeRenaming(VirtualFile virtualFile) {

    }

    @Override
    public void afterRenaming(VirtualFile oldVirtualFile, VirtualFile newVirtualFile) {

    }

    @Override
    public void beforeCreation(VirtualFile parent, String filename) {

    }

    @Override
    public void afterCreation(VirtualFile parent, VirtualFile virtualFile) {

    }

    @Override
    public void beforeDeletion(VirtualFile virtualFile) {

    }

    @Override
    public void afterDeletion(VirtualFile virtualFile) {

    }
}
