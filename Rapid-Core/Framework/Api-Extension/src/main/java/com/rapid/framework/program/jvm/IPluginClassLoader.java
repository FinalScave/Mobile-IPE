package com.rapid.framework.program.jvm;

/**
 * 插件ClassLoader接口
 */
public interface IPluginClassLoader<D extends PluginDescriptor, P extends Plugin<D>> {
    /**
     * 根据当前ClassLoader获得插件对象
     */
    PluginWrapper<D, P> getPluginWrapper();
}
