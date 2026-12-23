package com.rapid.framework.extension.point;

/**
 * 扩展点接口
 */
public interface ExtensionPoint {
    /**
     * 获取扩展点名称
     * @return 扩展点名称
     */
    String getName();

    /**
     * 获取扩展点激活器
     * @return 扩展点激活器
     */
    Activator<?> getActivator();
}
