package com.rapid.api.ext.plugin;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;

import com.rapid.api.Platform;
import com.rapid.framework.program.ProgramDescriptor;
import com.rapid.framework.program.ProgramManager;
import com.rapid.framework.program.android.DvmPluginClassLoader;
import com.rapid.framework.program.android.DvmPluginDescriptor;
import com.rapid.framework.program.wrapper.ProgramWrapper;
import com.rapid.program.impl.manager.ProgramManagerImpl;

/**
 * Android插件环境工具类
 *
 * @author Scave
 */
public final class AndroidPlugins extends JavaPlugins {
    /**
     * 通过插件类对象获取插件Context
     *
     * @param obj 插件类对象
     * @return Context实例
     */
    public static Context getContext(Object obj) {
        if (obj == null) {
            return Platform.getApplicationContext();
        }
        return getContext(obj.getClass());
    }

    /**
     * 通过插件类获取插件Context
     *
     * @param clazz 插件类
     * @return Context实例
     */
    public static Context getContext(Class<?> clazz) {
        ClassLoader classLoader = clazz.getClassLoader();
        if (classLoader instanceof DvmPluginClassLoader) {
            return ((DvmPluginClassLoader) classLoader).getPluginWrapper().getDescriptor().getApplication();
        } else {
            return Platform.getApplicationContext();
        }
    }

    /**
     * 通过插件包名获取指定插件的Resources
     *
     * @param id 插件ID
     * @return 对应插件Resources实例
     */
    public static Resources getPluginResources(String id) {
        ProgramManager programManager = ProgramManagerImpl.getInstance();
        ProgramWrapper<?, ?, ?> programWrapper = programManager.findProgramWrapper(id);
        if (programWrapper == null) {
            return null;
        }
        ProgramDescriptor descriptor = programWrapper.getDescriptor();
        if (descriptor instanceof DvmPluginDescriptor) {
            return ((DvmPluginDescriptor) descriptor).getResources();
        }
        return Platform.getApplicationContext().getResources();
    }

    /**
     * 通过插件包名获取指定插件的Assets资源
     *
     * @param id 插件ID
     * @return 对应插件AssetManager实例
     */
    public static AssetManager getPluginAssets(String id) {
        ProgramManager programManager = ProgramManagerImpl.getInstance();
        ProgramWrapper<?, ?, ?> programWrapper = programManager.findProgramWrapper(id);
        if (programWrapper == null) {
            return null;
        }
        ProgramDescriptor descriptor = programWrapper.getDescriptor();
        if (descriptor instanceof DvmPluginDescriptor) {
            return ((DvmPluginDescriptor) descriptor).getAssetManager();
        }
        return Platform.getApplicationContext().getAssets();
    }
}
