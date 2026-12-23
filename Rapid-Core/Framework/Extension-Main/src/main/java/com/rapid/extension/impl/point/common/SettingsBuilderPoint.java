package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.SettingsBuilderActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.settingsBuilder", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.settingsBuilder.class"
        )
})
public class SettingsBuilderPoint implements ExtensionPoint {
    private SettingsBuilderActivator activator = new SettingsBuilderActivator();

    @Override
    public String getName() {
        return ExtensionPoints.SETTINGS_BUILDER;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
