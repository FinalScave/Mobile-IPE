package com.rapid.internal.assembly.project;

import com.rapid.api.Unit;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.framework.Rapid;
import com.rapid.framework.extension.assembly.Assembler;

public class ProjectFrameworkAssembler implements Assembler<ProjectFramework> {

    @Override
    public ProjectFramework assemble(int unitId, String identifier) {
        return Rapid.getInstance().getFramework(Unit.Keys.PROJECT);
    }
}