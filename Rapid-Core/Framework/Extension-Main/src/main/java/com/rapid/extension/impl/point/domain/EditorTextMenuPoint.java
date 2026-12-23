package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.EditorTextMenuActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.menu.editor.text", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.menu.editor.text.class"
        )
})
public class EditorTextMenuPoint implements ExtensionPoint {
    private EditorTextMenuActivator activator = new EditorTextMenuActivator();

    @Override
    public String getName() {
        return ExtensionPoints.EDITOR_MENU_TEXT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
