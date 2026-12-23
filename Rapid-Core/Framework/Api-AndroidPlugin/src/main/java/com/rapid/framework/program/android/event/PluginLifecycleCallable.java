package com.rapid.framework.program.android.event;

import android.net.Uri;

import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.event.ProgramLifecycle;

/**
 * 插件事件
 */
public interface PluginLifecycleCallable extends ProgramLifecycle<DvmPluginDescriptor> {

    /**
     * 当界面可见时触发该事件
     */
    void onUiVisible();

    /**
     * 被URI启动
     * @param uri 启动的Uri对象
     */
    void openByUri(Uri uri);
}
