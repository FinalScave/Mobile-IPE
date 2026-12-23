package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.DataBeanActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.dataBean", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.dataBean.class"
        ),
        @PointConfigDescription(
                name = "name",
                key = "platform.dataBean.name"
        ),
        @PointConfigDescription(
                name = "attributes",
                key = "platform.dataBean.attributes"
        )
})
public class DataBeanPoint implements ExtensionPoint {
    private DataBeanActivator activator = new DataBeanActivator();

    @Override
    public String getName() {
        return ExtensionPoints.DATA_BEAN;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
