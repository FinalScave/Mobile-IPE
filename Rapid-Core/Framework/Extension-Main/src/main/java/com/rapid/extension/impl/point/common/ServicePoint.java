package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.ServiceActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.service", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.service.class"
        ),
        @PointConfigDescription(
                name = "implClass",
                key = "platform.service.implClass"
        )
})
public class ServicePoint implements ExtensionPoint {
    private ServiceActivator activator = new ServiceActivator();

    @Override
    public String getName() {
        return ExtensionPoints.SERVICE;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
