package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.IconActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.icon", configs = {
        @PointConfigDescription(
                name = "key",
                key = "platform.icon.key"
        ),
        @PointConfigDescription(
                name = "fileType",
                key = "platform.icon.fileType"
        ),
        @PointConfigDescription(
                name = "fileTypes",
                key = "platform.icon.fileTypes"
        ),
        @PointConfigDescription(
                name = "path",
                key = "platform.icon.path"
        )
})
public class IconPoint implements ExtensionPoint {
    private IconActivator activator = new IconActivator();

    @Override
    public String getName() {
        return ExtensionPoints.ICON;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
