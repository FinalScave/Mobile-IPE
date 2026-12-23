package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.PSObjectCreateOptionActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.file.creationOption", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.file.creationOption.class"
        )
}, scoped = true)
public class PSObjectCreateOptionPoint implements ExtensionPoint {
    private PSObjectCreateOptionActivator activator = new PSObjectCreateOptionActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_FILE_CREATE_OPTION;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
