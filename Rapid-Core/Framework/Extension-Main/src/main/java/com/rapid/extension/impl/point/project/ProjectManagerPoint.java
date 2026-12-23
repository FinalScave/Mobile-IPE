package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ProjectManagerActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.manager", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.manager.class"
        )
})
public class ProjectManagerPoint implements ExtensionPoint {
    private ProjectManagerActivator activator = new ProjectManagerActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_MANAGER;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
