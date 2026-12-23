package com.rapid.extension.impl.point.domain;

import com.rapid.extension.impl.activation.domain.DomainEditMenuActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "domain.menu.edit", configs = {
        @PointConfigDescription(
                name = "class",
                key = "domain.menu.edit.class"
        )
})
public class DomainEditMenuPoint implements ExtensionPoint {
    private DomainEditMenuActivator activator = new DomainEditMenuActivator();

    @Override
    public String getName() {
        return ExtensionPoints.DOMAIN_MENU_EDIT;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
