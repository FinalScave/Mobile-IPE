package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.WindowTabMenuActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.menu.windowTab", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.menu.windowTab.class"
        )
})
public class WindowTabMenuPoint implements ExtensionPoint {
    private WindowTabMenuActivator activator = new WindowTabMenuActivator();

    @Override
    public String getName() {
        return ExtensionPoints.DOMAIN_MENU_TAB;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
