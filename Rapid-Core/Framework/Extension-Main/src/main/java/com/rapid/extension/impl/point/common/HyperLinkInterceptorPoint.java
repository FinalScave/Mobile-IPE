package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.HyperLinkInterceptorActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.hyperLinkInterceptor", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.hyperLinkInterceptor.class"
        )
})
public class HyperLinkInterceptorPoint implements ExtensionPoint {
    private HyperLinkInterceptorActivator activator = new HyperLinkInterceptorActivator();

    @Override
    public String getName() {
        return ExtensionPoints.HYPERLINK_INTERCEPTOR;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
