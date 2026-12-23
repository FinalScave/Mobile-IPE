package com.rapid.extension.impl.activation.project;

import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.FileMenuAction;
import com.rapid.api.framework.project.file.FileMenuService;
import com.rapid.extension.impl.activation.MenuActivator;
import com.rapid.framework.data.Key;

/**
 * 编辑器代码菜单启动器
 */
public class FileMenuActivator extends MenuActivator<FileMenuAction, FileMenuService> {

    @Override
    public Key<FileMenuService> getKey() {
        return ProjectServiceKeys.FILE_MENU;
    }
}
