package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.SystemReceiverEventActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.event.systemReceiver", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.event.systemReceiver.class"
        )
}, scoped = true)
public class SystemReceiverEventPoint implements ExtensionPoint {
    private SystemReceiverEventActivator activator = new SystemReceiverEventActivator();

    @Override
    public String getName() {
        return ExtensionPoints.SYSTEM_RECEIVER_EVENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
