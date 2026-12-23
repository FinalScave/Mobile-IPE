package com.rapid.extension.impl.point.project;

import com.rapid.extension.impl.activation.project.OperatorProviderActivator;
import com.rapid.internal.extension.ExtensionPoints;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "project.language.operatorProvider", configs = {
        @PointConfigDescription(
                name = "class",
                key = "project.language.operatorProvider.class"
        ),
        @PointConfigDescription(
                name = "id",
                key = "project.language.operatorProvider.id"
        )
}, scoped = true)
public class OperatorProviderPoint implements ExtensionPoint {
    private OperatorProviderActivator activator = new OperatorProviderActivator();

    @Override
    public String getName() {
        return ExtensionPoints.LANGUAGE_OPERATOR;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
