package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.IntentLaunchHandlerActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.intentLaunchHandler", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.intentLaunchHandler.class"
        )
})
public class IntentLaunchHandlerPoint implements ExtensionPoint {
    private IntentLaunchHandlerActivator activator = new IntentLaunchHandlerActivator();

    @Override
    public String getName() {
        return ExtensionPoints.INTENT_LAUNCH_HANDLER;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
