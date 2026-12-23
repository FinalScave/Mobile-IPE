package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.EditorThemeActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.theme.editor", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.theme.editor.class"
        )
})
public class EditorThemePoint implements ExtensionPoint {
    private EditorThemeActivator activator = new EditorThemeActivator();

    @Override
    public String getName() {
        return ExtensionPoints.EDITOR_THEME;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
