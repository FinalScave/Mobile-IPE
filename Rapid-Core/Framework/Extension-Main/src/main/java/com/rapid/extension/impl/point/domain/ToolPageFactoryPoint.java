package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.ToolPageFactoryActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.toolPageFactory", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.toolPageFactory.class"
        )
})
public class ToolPageFactoryPoint implements ExtensionPoint {
    private ToolPageFactoryActivator activator = new ToolPageFactoryActivator();

    @Override
    public String getName() {
        return ExtensionPoints.TOOL_PAGE_FACTORY;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
