package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.PSObjectExpandOptionActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.file.expansionCase", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.file.expansionCase.class"
        ),
        @PointConfigDescription(
                name = "fileTypes",
                key = "project.file.expansionCase.fileTypes"
        )
}, scoped = true)
public class PSObjectExpandOptionPoint implements ExtensionPoint {
    private PSObjectExpandOptionActivator activator = new PSObjectExpandOptionActivator();

    @Override
    public String getName() {
        return ExtensionPoints.PROJECT_FILE_EXPAND_OPTION;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
