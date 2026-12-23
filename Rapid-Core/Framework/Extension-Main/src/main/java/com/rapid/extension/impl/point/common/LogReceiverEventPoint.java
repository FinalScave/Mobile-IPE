package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.LogReceiverEventActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.event.logReceiver", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.event.logReceiver.class"
        )
}, scoped = true)
public class LogReceiverEventPoint implements ExtensionPoint {
    private LogReceiverEventActivator activator = new LogReceiverEventActivator();

    @Override
    public String getName() {
        return ExtensionPoints.LOG_RECEIVER_EVENT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
