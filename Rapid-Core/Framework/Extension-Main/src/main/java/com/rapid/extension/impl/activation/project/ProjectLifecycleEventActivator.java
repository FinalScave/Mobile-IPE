package com.rapid.extension.impl.activation.project;

import com.rapid.api.framework.project.ProjectEventKeys;
import com.rapid.api.framework.project.primary.ProjectLifecycleEvent;
import com.rapid.extension.impl.activation.EventActivator;
import com.rapid.framework.data.Key;

public class ProjectLifecycleEventActivator extends EventActivator<ProjectLifecycleEvent> {

    @Override
    public Key<ProjectLifecycleEvent> getEventKey() {
        return ProjectEventKeys.LIFECYCLE;
    }
}
