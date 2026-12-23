package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.WindowFactoryActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.windowFactory", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.windowFactory.class"
        ),
        @PointConfigDescription(
                name = "channel",
                key = "domain.windowFactory.channel"
        )
})
public class WindowFactoryPoint implements ExtensionPoint {
    private WindowFactoryActivator activator = new WindowFactoryActivator();

    @Override
    public String getName() {
        return ExtensionPoints.WINDOW_FACTORY;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
