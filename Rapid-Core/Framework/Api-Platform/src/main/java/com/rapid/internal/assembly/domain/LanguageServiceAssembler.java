package com.rapid.internal.assembly.domain;

import com.rapid.api.Unit;
import com.rapid.api.framework.domain.DomainServiceKeys;
import com.rapid.api.framework.project.ProjectFramework;
import com.rapid.api.framework.project.ProjectServiceKeys;
import com.rapid.api.project.service.LanguageManager;
import com.rapid.api.project.ProjectManager;
import com.rapid.framework.Rapid;
import com.rapid.framework.extension.assembly.Assembler;

public class LanguageServiceAssembler implements Assembler<LanguageManager> {
    @Override
    public LanguageManager assemble(int unitId, String identifier) {
        if (unitId == Unit.PROJECT.id) {
            ProjectFramework projectFramework = Rapid.getInstance().getFramework(Unit.Keys.PROJECT);
            ProjectManager<?> manager = projectFramework.getManager(identifier);
            return manager.getService(LanguageManager.class);
        } else {
            return Rapid.getInstance().getService(ProjectServiceKeys.LANGUAGE);
        }
    }
}
