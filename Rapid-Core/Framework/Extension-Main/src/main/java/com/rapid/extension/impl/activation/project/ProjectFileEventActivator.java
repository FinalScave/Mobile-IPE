package com.rapid.extension.impl.activation.project;

import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.project.event.ProjectFileEvent;
import com.rapid.extension.impl.activation.EventActivator;
import com.rapid.framework.data.Key;

public class ProjectFileEventActivator extends EventActivator<ProjectFileEvent> {

    @Override
    public Key<ProjectFileEvent> getEventKey() {
        return ProjectEventKeys.FILE;
    }
}
