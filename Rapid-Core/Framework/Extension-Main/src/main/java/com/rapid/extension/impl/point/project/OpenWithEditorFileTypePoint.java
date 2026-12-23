package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.OpenWithEditorFileTypeActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.file.openWithEditor", configs = {
        @PointConfigDescription(
                name = "fileTypes",
                key = "project.file.openWithEditor.fileTypes"
        )
})
public class OpenWithEditorFileTypePoint implements ExtensionPoint {
    private OpenWithEditorFileTypeActivator activator = new OpenWithEditorFileTypeActivator();

    @Override
    public String getName() {
        return ExtensionPoints.FILE_OPEN_WITH_EDITOR;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
