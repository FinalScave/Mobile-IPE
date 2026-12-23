package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.LanguageFactoryActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.language", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.language.class"
        )
}, scoped = true)
public class LanguageFactoryPoint implements ExtensionPoint {
    private LanguageFactoryActivator activator = new LanguageFactoryActivator();

    @Override
    public String getName() {
        return ExtensionPoints.LANGUAGE_FACTORY;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
