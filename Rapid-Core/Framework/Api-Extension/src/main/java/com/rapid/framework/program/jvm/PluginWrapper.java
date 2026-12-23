package com.rapid.framework.program.jvm;

import com.rapid.framework.program.jvm.model.PluginModel;
import com.rapid.framework.program.wrapper.ProgramWrapper;

/**
 * 插件包装器接口
 */
public interface PluginWrapper<D extends PluginDescriptor, P extends Plugin<D>>
        extends ProgramWrapper<PluginModel, D, P> {

}
