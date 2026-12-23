package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.WindowEventActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.event.window", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.event.window.class"
        )
}, scoped = true)
public class WindowEventPoint implements ExtensionPoint {
    private WindowEventActivator activator = new WindowEventActivator();

    @Override
    public String getName() {
        return ExtensionPoints.WINDOW_EVENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
