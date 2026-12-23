package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.PSObjectOpenOptionActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.file.openingOption", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.file.openingOption.class"
        ),
        @PointConfigDescription(
                name = "fileTypes",
                key = "project.file.openingOption.fileTypes"
        ),
        @PointConfigDescription(
                name = "override",
                key = "project.file.openingOption.override"
        )
}, scoped = true)
public class PSObjectOpenOptionPoint implements ExtensionPoint {
    private PSObjectOpenOptionActivator activator = new PSObjectOpenOptionActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_FILE_OPEN_OPTION;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
