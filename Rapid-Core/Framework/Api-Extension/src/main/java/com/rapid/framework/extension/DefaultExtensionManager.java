package com.rapid.framework.extension;

import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;

import java.util.ArrayList;
import java.util.List;

/**
 * 基础扩展点管理器
 */
public class DefaultExtensionManager implements ExtensionManager {
    private List<ExtensionPoint> points = new ArrayList<>();

    @Override
    public void registerExtensionPoint(ExtensionPoint point) {
        points.add(point);
    }

    @Override
    public Activator<?> getPointActivator(String pointName) {
        for (ExtensionPoint point : points) {
            if (point.getName().equalsIgnoreCase(pointName)) {
                return point.getActivator();
            }
        }
        return null;
    }

    @Override
    public Iterable<ExtensionPoint> getExtensionPoints() {
        return points;
    }

    @Override
    public void dispose() {
        points.clear();
        points = null;
    }
}
