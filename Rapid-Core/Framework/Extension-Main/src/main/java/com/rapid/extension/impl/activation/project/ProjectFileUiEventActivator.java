package com.rapid.extension.impl.activation.project;

import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.framework.project.file.ProjectFileUiEvent;
import com.rapid.extension.impl.activation.EventActivator;
import com.rapid.framework.data.Key;

public class ProjectFileUiEventActivator extends EventActivator<ProjectFileUiEvent> {

    @Override
    public Key<ProjectFileUiEvent> getEventKey() {
        return ProjectEventKeys.FILE_UI;
    }
}
