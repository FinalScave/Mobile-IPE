package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ProjectFileEventActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.event.file", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.event.file.class"
        )
}, scoped = true)
public class ProjectFileEventPoint implements ExtensionPoint {
    private ProjectFileEventActivator activator = new ProjectFileEventActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_FILE_EVENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
