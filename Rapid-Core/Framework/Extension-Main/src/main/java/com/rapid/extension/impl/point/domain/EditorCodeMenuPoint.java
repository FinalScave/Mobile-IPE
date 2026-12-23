package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.EditorCodeMenuActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.menu.editor.code", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.menu.editor.code.class"
        )
})
public class EditorCodeMenuPoint implements ExtensionPoint {
    private EditorCodeMenuActivator activator = new EditorCodeMenuActivator();

    @Override
    public String getName() {
        return ExtensionPoints.EDITOR_MENU_CODE;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
