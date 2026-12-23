package com.rapid.internal.assembly.project;

import com.rapid.api.Platform;
import com.rapid.api.Unit;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectFileExtender;
import com.rapid.framework.extension.assembly.Assembler;

public class ProjectFileTypeServiceAssembler implements Assembler<ProjectFileExtender> {
    @Override
    public ProjectFileExtender assemble(int unitId, String identifier) {
        if (unitId == Unit.PROJECT.id) {
            /*ProjectFramework projectFramework = Rapid.getInstance().getFramework(Unit.Keys.PROJECT);
            ProjectManager<?> manager = projectFramework.getManager(identifier);
            if (manager == null) {
                return null;
            }
            return manager.getFileManager();*/
            return null;
        } else {
            return Platform.getService(ProjectServiceKeys.FILE_EXTENSION);
        }
    }
}
