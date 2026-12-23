package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ProjectTemplateActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.template", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.template.class"
        )
}, scoped = true)
public class ProjectTemplatePoint implements ExtensionPoint {
    private ProjectTemplateActivator activator = new ProjectTemplateActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_TEMPLATE;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
