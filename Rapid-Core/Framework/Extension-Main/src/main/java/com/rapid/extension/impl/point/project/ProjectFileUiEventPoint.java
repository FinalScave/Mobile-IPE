package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ProjectFileUiEventActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.event.fileUi", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.event.fileUi.class"
        )
}, scoped = true)
public class ProjectFileUiEventPoint implements ExtensionPoint {
    private ProjectFileUiEventActivator activator = new ProjectFileUiEventActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_FILE_UI_EVENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
