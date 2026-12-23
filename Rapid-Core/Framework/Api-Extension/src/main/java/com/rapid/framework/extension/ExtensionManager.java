package com.rapid.framework.extension;

import com.rapid.framework.extension.point.Activator;
import com.rapid.framework.extension.point.ExtensionPoint;
import com.rapid.framework.service.Service;

/**
 * 扩展管理器
 */
public interface ExtensionManager extends Service {
    /**
     * 注册扩展点
     * @param point 具体的扩展点
     */
    void registerExtensionPoint(ExtensionPoint point);

    /**
     * 获取指定扩展点的激活器
     * @param pointName 扩展点名称
     */
    Activator<?> getPointActivator(String pointName);

    /**
     * 获取所有扩展点
     */
    Iterable<ExtensionPoint> getExtensionPoints();
}
