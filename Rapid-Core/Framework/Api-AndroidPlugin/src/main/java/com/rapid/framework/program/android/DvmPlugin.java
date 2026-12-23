package com.rapid.framework.program.android;

import com.rapid.framework.program.android.event.PluginLifecycleCallable;

/**
 * Android插件基础接口
 *
 * @author Scave
 */
public interface DvmPlugin extends com.rapid.framework.program.jvm.Plugin<DvmPluginDescriptor>,
        PluginLifecycleCallable {
}
