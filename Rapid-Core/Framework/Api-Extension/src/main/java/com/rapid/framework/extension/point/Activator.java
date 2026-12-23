package com.rapid.framework.extension.point;

import com.rapid.framework.program.jvm.PluginWrapper;

/**
 * 扩展点启动器
 * @author Scave
 */
public interface Activator<T> {

    /**
     * 从指定插件启动扩展点功能
     * @param wrapper 插件信息
     * @param data 扩展点数据
     */
    void activate(PluginWrapper<?, ?> wrapper, T data) throws Exception;
}
