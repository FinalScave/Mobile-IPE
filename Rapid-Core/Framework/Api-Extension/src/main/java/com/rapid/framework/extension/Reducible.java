package com.rapid.framework.extension;

import com.rapid.framework.annotation.Desc;

/**
 * 支持组件热卸载的容器接口
 */
public interface Reducible {
    /**
     * 卸载指定插件的所有组件
     * @param classLoader 插件的ClassLoader对象
     */
    void reduceBy(@Desc("Most of the time, it's IPluginClassLoader") ClassLoader classLoader);

    /**
     * 卸载指定插件的所有组件
     * @param id 插件ID
     */
    //void unloadWithId(String id);
}
