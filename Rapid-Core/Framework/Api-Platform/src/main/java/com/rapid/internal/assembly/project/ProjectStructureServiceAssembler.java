package com.rapid.internal.assembly.project;

import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.framework.project.file.ProjectStructureService;
import com.rapid.internal.assembly.GlobalServiceAssembler;
import com.rapid.framework.data.Key;

public class ProjectStructureServiceAssembler extends GlobalServiceAssembler<ProjectStructureService> {
    @Override
    public Key<ProjectStructureService> getKey() {
        return ProjectServiceKeys.STRUCTURE;
    }
}
