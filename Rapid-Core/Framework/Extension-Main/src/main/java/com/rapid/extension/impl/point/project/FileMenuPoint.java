package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.FileMenuActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.menu.file", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.menu.file.class"
        )
})
public class FileMenuPoint implements ExtensionPoint {
    private FileMenuActivator activator = new FileMenuActivator();

    @Override
    public String getName() {
        return ExtensionPoints.FILE_MENU;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
