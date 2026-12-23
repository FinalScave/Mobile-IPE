package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.CreateProjectOptionActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.creationOption", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.creationOption.class"
        )
})
public class CreateProjectOptionPoint implements ExtensionPoint {
    private CreateProjectOptionActivator activator = new CreateProjectOptionActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_CREATE_OPTION;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
