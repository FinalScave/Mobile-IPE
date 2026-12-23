package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ComponentFactoryActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.component", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.component.class"
        )
})
public class ComponentFactoryPoint implements ExtensionPoint {
    private ComponentFactoryActivator activator = new ComponentFactoryActivator();

    @Override
    public String getName() {
        return ExtensionPoints.COMPONENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
