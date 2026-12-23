package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.CommandActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.command", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.command.class"
        )
})
public class CommandPoint implements ExtensionPoint {
    private CommandActivator activator = new CommandActivator();

    @Override
    public String getName() {
        return ExtensionPoints.COMMAND;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
