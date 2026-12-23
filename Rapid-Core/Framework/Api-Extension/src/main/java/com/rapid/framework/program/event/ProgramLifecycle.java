package com.rapid.framework.program.event;

import com.rapid.framework.program.ProgramDescriptor;

/**
 * 微程序生命周期事件
 */
public interface ProgramLifecycle<D extends ProgramDescriptor> {
    /**
     * 载入微程序，每次启动书契都会调用该方法
     * @param descriptor 微程序描述信息
     */
    void onInit(D descriptor);

    /**
     * 激活插件
     */
    void activate();

    /**
     * 停止插件的一切活动,通常用于热卸载插件。
     * 卸载插件后是否需要重启,由两个条件决定:
     * <ul>
     *     <li>插件是否具有 PluginApplication</li>
     *     <li>deactivate 方法是否返回 true</li>
     * </ul>
     */
    boolean deactivate();

    /**
     * 微程序首次安装时触发该事件
     */
    void onInstall();

    /**
     * 微程序卸载时触发该事件
     */
    void onUninstall();
}
