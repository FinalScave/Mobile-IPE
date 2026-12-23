package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.EditorColorConfigActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.editor.colorConfig", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.editor.colorConfig.class"
        )
})
public class EditorColorConfigPoint implements ExtensionPoint {
    private EditorColorConfigActivator activator = new EditorColorConfigActivator();

    @Override
    public String getName() {
        return ExtensionPoints.EDITOR_COLOR_CONFIG;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
