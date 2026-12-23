package com.rapid.extension.impl.point.common;

import com.rapid.extension.impl.activation.common.SearchEngineActivator;
import com.rapid.framework.document.annotation.PointConfigDescription;
import com.rapid.framework.document.annotation.PointDescription;
import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.internal.extension.ExtensionPoints;

@PointDescription(
        bundle = "com.rapid.api.extension-points",
        key = "platform.searchEngine", configs = {
        @PointConfigDescription(
                name = "class",
                key = "platform.searchEngine.class"
        )
})
public class SearchEnginePoint implements ExtensionPoint {
    private SearchEngineActivator activator = new SearchEngineActivator();

    @Override
    public String getName() {
        return ExtensionPoints.SEARCH_ENGINE;
    }

    @Override
    public Activator<?> getActivator() {
        return activator;
    }
}
