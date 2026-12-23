package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ProjectLifecycleEventActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.event.lifecycle", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.event.lifecycle.class"
        )
}, scoped = true)
public class ProjectLifecycleEventPoint implements ExtensionPoint {
    private ProjectLifecycleEventActivator activator = new ProjectLifecycleEventActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_LIFECYCLE_EVENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
