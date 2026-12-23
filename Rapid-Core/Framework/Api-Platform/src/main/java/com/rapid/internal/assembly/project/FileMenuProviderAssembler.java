package com.rapid.internal.assembly.project;

import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.FileMenuService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class FileMenuProviderAssembler extends GlobalServiceAssembler<FileMenuService> {
    @Override
    public Key<FileMenuService> getKey() {
        return ProjectServiceKeys.FILE_MENU;
    }
}
