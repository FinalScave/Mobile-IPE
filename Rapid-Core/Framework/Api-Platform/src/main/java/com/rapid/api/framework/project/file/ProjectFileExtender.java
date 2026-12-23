package com.rapid.api.framework.project.file;

import com.rapid.api.Unit;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.api.project.structure.FileExtender;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.annotation.MultiUnitInstance;
import com.rapid.framework.extension.annotation.ExtendBy;
import com.rapid.framework.service.Service;
import com.rapid.internal.assembly.project.ProjectFileTypeServiceAssembler;

/**
 * 工程文件管理器
 */
@ExtendBy({
        ExtensionPoints.PROJECT_FILE_OPEN_OPTION,
        ExtensionPoints.PROJECT_CREATE_OPTION,
        ExtensionPoints.PROJECT_FILE_EXPAND_OPTION,
        ExtensionPoints.FILE_OPEN_WITH_EDITOR
})
@AssembleBy(ProjectFileTypeServiceAssembler.class)
@MultiUnitInstance({Unit.Ids.PROJECT, Unit.Ids.GLOBAL})
public interface ProjectFileExtender extends Service, FileExtender {
}
