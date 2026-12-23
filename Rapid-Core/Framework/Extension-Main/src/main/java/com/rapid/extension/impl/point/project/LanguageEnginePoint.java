package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.LanguageEngineActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.language.engine", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.language.engine.class"
        ),
        @PointConfigDescription(
                name = "language",
                key = "project.language.engine.id"
        )
}, scoped = true)
public class LanguageEnginePoint implements ExtensionPoint {
    private LanguageEngineActivator activator = new LanguageEngineActivator();

    @Override
    public String getName() {
        return ExtensionPoints.LANGUAGE_ENGINE;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
