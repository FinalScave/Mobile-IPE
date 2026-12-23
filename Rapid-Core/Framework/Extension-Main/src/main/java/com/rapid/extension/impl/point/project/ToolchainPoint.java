package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.ToolchainActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.toolchain", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.toolchain.class"
        ),
        @PointConfigDescription(
                name = "tool",
                key = "project.toolchain.tool"
        )
})
public class ToolchainPoint implements ExtensionPoint {
    private final ToolchainActivator activator = new ToolchainActivator();

    @Override
    public String getName() {
        return ExtensionPoints.TOOLCHAIN;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
