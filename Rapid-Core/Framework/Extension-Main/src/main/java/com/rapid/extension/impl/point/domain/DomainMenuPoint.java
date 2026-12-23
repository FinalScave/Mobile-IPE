package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.DomainMenuActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.menu", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.menu.class"
        )
})
public class DomainMenuPoint implements ExtensionPoint {
    private DomainMenuActivator activator = new DomainMenuActivator();

    @Override
    public String getName() {
        return ExtensionPoints.DOMAIN_MENU;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
